package com.pinecone.cli;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;


import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class ResultEntryBrowser {

    private final HttpClient httpClient;
    private final String backendBaseUrl;
    private HttpServer server;
    private final CountDownLatch keepAlive = new CountDownLatch(1);

    public ResultEntryBrowser(String backendBaseUrl) {
        this.backendBaseUrl = backendBaseUrl.endsWith("/") ? backendBaseUrl.substring(0, backendBaseUrl.length() - 1) : backendBaseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public void start(Long userId) throws Exception {
        start(userId, "localhost", 3001);
    }

    public void start(Long userId, String host, int port) throws Exception {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Invalid port: " + port);
        }
        try {
            server = HttpServer.create(new InetSocketAddress(host, port == 0 ? 0 : port), 0);
        } catch (IOException bindFailed) {
            if (port == 0) {
                throw bindFailed;
            }
            throw new IOException("Could not bind to http://" + host + ":" + port + "/ (port in use). Choose another --port.", bindFailed);
        }

        server.createContext("/", exchange -> {
            try {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    send(exchange, 405, "Method Not Allowed", "text/plain");
                    return;
                }
                String html = html(userId);
                send(exchange, 200, html, "text/html; charset=utf-8");
            } catch (Exception e) {
                e.printStackTrace();
                send(exchange, 500, "Internal Server Error", "text/plain; charset=utf-8");
            }
        });

        server.createContext("/api/users", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            proxyGet(exchange, "/api/users");
        });

        server.createContext("/api/appointments", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
            String uid = query.get("userId");
            if (uid == null || uid.isBlank()) {
                send(exchange, 400, "{\"error\":\"userId is required\"}", "application/json");
                return;
            }
            String endpoint = "/api/appointments/user/" + urlEncodePath(uid);
            proxyGet(exchange, endpoint);
        });

        server.createContext("/api/appointments/status", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            try {
                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                String appointmentId = query.get("appointmentId");
                String status = query.get("status");
                if (appointmentId == null || appointmentId.isBlank() || status == null || status.isBlank()) {
                    send(exchange, 400, "{\"message\":\"appointmentId and status are required\"}", "application/json");
                    return;
                }

                String patchBody = "{\"status\":\"" + status.replace("\"", "\\\"") + "\"}";
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(backendBaseUrl + "/api/appointments/" + appointmentId + "/status"))
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(patchBody))
                        .build();
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                String contentType = resp.headers().firstValue("Content-Type").orElse("application/json");
                send(exchange, resp.statusCode(), resp.body() == null ? "" : resp.body(), contentType);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                send(exchange, 500, "{\"error\":\"request interrupted\"}", "application/json");
            } catch (Exception e) {
                send(exchange, 502, "{\"error\":\"backend unavailable\"}", "application/json");
            }
        });

        server.createContext("/api/home-kit-orders", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
            String uid = query.get("userId");
            if (uid == null || uid.isBlank()) {
                send(exchange, 400, "{\"error\":\"userId is required\"}", "application/json");
                return;
            }
            String endpoint = "/api/home-kits/orders/user/" + urlEncodePath(uid);
            proxyGet(exchange, endpoint);
        });

        server.createContext("/api/home-kit-orders/status", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            try {
                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                String orderId = query.get("orderId");
                String status = query.get("status");
                if (orderId == null || orderId.isBlank() || status == null || status.isBlank()) {
                    send(exchange, 400, "{\"message\":\"orderId and status are required\"}", "application/json");
                    return;
                }

                String patchBody = "{\"status\":\"" + status.replace("\"", "\\\"") + "\"}";
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(backendBaseUrl + "/api/home-kits/orders/" + orderId + "/status"))
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(patchBody))
                        .build();
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                String contentType = resp.headers().firstValue("Content-Type").orElse("application/json");
                send(exchange, resp.statusCode(), resp.body() == null ? "" : resp.body(), contentType);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                send(exchange, 500, "{\"error\":\"request interrupted\"}", "application/json");
            } catch (Exception e) {
                send(exchange, 502, "{\"error\":\"backend unavailable\"}", "application/json");
            }
        });

        server.createContext("/api/results", exchange -> {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                String uid = query.get("userId");
                if (uid == null || uid.isBlank()) {
                    send(exchange, 400, "{\"error\":\"userId is required\"}", "application/json");
                    return;
                }
                String endpoint = "/api/results/user/" + urlEncodePath(uid);
                proxyGet(exchange, endpoint);
                return;
            }

            if (!"POST".equalsIgnoreCase(method)) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            String body = readAll(exchange.getRequestBody());
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(backendBaseUrl + "/api/results"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            try {
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                String contentType = resp.headers().firstValue("Content-Type").orElse("application/json");
                send(exchange, resp.statusCode(), resp.body() == null ? "" : resp.body(), contentType);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                send(exchange, 500, "{\"error\":\"request interrupted\"}", "application/json");
            } catch (Exception e) {
                send(exchange, 502, "{\"error\":\"backend unavailable\"}", "application/json");
            }
        });

        server.createContext("/api/results/", exchange -> {
            String method = exchange.getRequestMethod();
            if (!"PUT".equalsIgnoreCase(method)) {
                send(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            String path = exchange.getRequestURI().getPath();
            String prefix = "/api/results/";
            if (!path.startsWith(prefix) || path.length() <= prefix.length()) {
                send(exchange, 400, "{\"error\":\"result id is required\"}", "application/json");
                return;
            }
            String id = path.substring(prefix.length());
            if (id.isBlank()) {
                send(exchange, 400, "{\"error\":\"result id is required\"}", "application/json");
                return;
            }
            String body = readAll(exchange.getRequestBody());
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(backendBaseUrl + "/api/results/" + urlEncodePath(id)))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            try {
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                String contentType = resp.headers().firstValue("Content-Type").orElse("application/json");
                send(exchange, resp.statusCode(), resp.body() == null ? "" : resp.body(), contentType);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                send(exchange, 500, "{\"error\":\"request interrupted\"}", "application/json");
            } catch (Exception e) {
                send(exchange, 502, "{\"error\":\"backend unavailable\"}", "application/json");
            }
        });

        server.start();
        int boundPort = server.getAddress().getPort();
        URI uri = URI.create("http://" + host + ":" + boundPort + "/");
        System.out.println("Local server started on: " + uri);
        System.out.println("Backend base URL: " + backendBaseUrl);
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(uri);
        }
        System.out.println("Result entry page: " + uri);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop(0);
            } catch (Exception ignored) {
            } finally {
                keepAlive.countDown();
            }
        }));
        keepAlive.await();
    }

    private void proxyGet(HttpExchange exchange, String backendPath) throws IOException {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(backendBaseUrl + backendPath))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            String contentType = resp.headers().firstValue("Content-Type").orElse("application/json");
            send(exchange, resp.statusCode(), resp.body() == null ? "" : resp.body(), contentType);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            send(exchange, 500, "{\"error\":\"request interrupted\"}", "application/json");
        } catch (Exception e) {
            send(exchange, 502, "{\"error\":\"backend unavailable\"}", "application/json");
        }
    }

    private static String readAll(InputStream in) throws IOException {
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void send(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> map = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return map;
        }
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx == -1) {
                continue;
            }
            String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
            String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            map.put(k, v);
        }
        return map;
    }

    private static String urlEncodePath(String value) {
        return URI.create("http://localhost/" + value).getRawPath().substring(1);
    }

    private static String html(Long userId) {
        String userIdValue = userId == null ? "" : String.valueOf(userId);
        String template = """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1"/>
                  <title>Pinecone - Add Result</title>
                  <style>
                    body{font-family:Arial,Helvetica,sans-serif;margin:0;padding:24px}
                    .layout{display:flex;gap:16px;align-items:flex-start}
                    .main{flex:1;max-width:900px}
                    .sidebar{width:240px;position:sticky;top:24px;align-self:flex-start}
                    .row{display:flex;gap:16px;flex-wrap:wrap}
                    label{display:block;font-weight:600;margin:10px 0 6px}
                    input,select,textarea,button{font-size:14px;padding:10px;border:1px solid #ccc;border-radius:6px}
                    input[type="radio"]{width:auto;padding:0;border:none}
                    textarea{width:100%;min-height:90px}
                    .card{border:1px solid #e5e5e5;border-radius:10px;padding:16px;margin-top:14px}
                    .muted{color:#666}
                    .error{color:#b00020;white-space:pre-wrap}
                    .ok{color:#1b5e20;white-space:pre-wrap}
                    button{cursor:pointer;background:#4CAF50;color:#fff;border:none}
                    button[disabled]{background:#9ccc9c;cursor:not-allowed}
                    .wide{min-width:280px;flex:1}
                    .mode-item{display:flex;align-items:center;gap:8px;margin-top:10px}
                    .inline-label{display:inline;font-weight:600;margin:0}
                  </style>
                </head>
                <body>
                  <div class="layout">
                    <div class="main">
                      <h2>Admin tools</h2>
                      <div class="card">
                    <div class="row">
                      <div class="wide">
                        <label>User (click to select)</label>
                        <select id="userSelect" disabled>
                          <option value="">Load users...</option>
                        </select>
                        <input id="userId" value="__USER_ID__" style="display:none"/>
                        <div class="muted" id="userMeta"></div>
                      </div>
                      <div>
                        <label>&nbsp;</label>
                        <button id="loadUsers">Load users</button>
                      </div>
                    </div>
                    <div id="appointmentPanel">
                      <div>
                        <label>Appointment (click to select)</label>
                        <select id="appointmentSelect" disabled>
                          <option value="">Select an appointment...</option>
                        </select>
                        <div class="muted" id="appointmentMeta"></div>
                      </div>
                      <div class="row" id="appointmentStatusRow" style="margin-top:12px;display:none">
                        <div class="wide">
                          <label>Appointment status</label>
                          <select id="appointmentStatus" disabled>
                            <option value="SCHEDULED">SCHEDULED</option>
                            <option value="CONFIRMED">CONFIRMED</option>
                            <option value="COMPLETED">COMPLETED</option>
                            <option value="CANCELLED">CANCELLED</option>
                          </select>
                        </div>
                        <div>
                          <label>&nbsp;</label>
                          <button id="updateStatus" disabled>Update status</button>
                        </div>
                      </div>
                    </div>
                    <div id="orderPanel" style="display:none">
                      <div>
                        <label>Home kit order (click to select)</label>
                        <select id="orderSelect" disabled>
                          <option value="">Select an order...</option>
                        </select>
                        <div class="muted" id="orderMeta"></div>
                      </div>
                      <div class="row" id="orderStatusRow" style="margin-top:12px;display:none">
                        <div class="wide">
                          <label>Order status</label>
                          <select id="orderStatus" disabled>
                            <option value="PROCESSING">PROCESSING</option>
                            <option value="SHIPPED">SHIPPED</option>
                            <option value="DELIVERED">DELIVERED</option>
                            <option value="CANCELLED">CANCELLED</option>
                          </select>
                        </div>
                        <div>
                          <label>&nbsp;</label>
                          <button id="updateOrderStatus" disabled>Update status</button>
                        </div>
                      </div>
                    </div>
                  </div>
                
                  <div class="card" id="resultCard" style="display:none">
                    <div class="row">
                      <div class="wide">
                        <label>Result date/time</label>
                        <input id="resultDate" type="datetime-local"/>
                      </div>
                      <div class="wide">
                        <label>Image (optional)</label>
                        <input id="imageFile" type="file" accept="image/*"/>
                      </div>
                    </div>
                
                    <label>Notes</label>
                    <textarea id="notes" placeholder="Optional notes..."></textarea>
                
                    <label>Result</label>
                    <textarea id="result" placeholder="Enter result details..."></textarea>

                    <div id="existingImageWrap" style="display:none;margin-top:12px">
                      <label>Existing image</label>
                      <img id="existingImage" alt="Existing result image" style="max-width:100%;border:1px solid #e5e5e5;border-radius:10px"/>
                      <div class="muted" id="existingImageMeta" style="margin-top:6px"></div>
                    </div>
                
                    <div class="row" style="margin-top:12px">
                      <button id="submit" disabled>Save result</button>
                    </div>
                
                    <div id="status" class="muted" style="margin-top:12px"></div>
                  </div>

                    </div>
                    <div class="sidebar">
                      <div class="card">
                        <div style="font-weight:700">Manage</div>
                        <div class="mode-item">
                          <input id="modeAppointments" type="radio" name="mode" value="appointments" checked/>
                          <label class="inline-label" for="modeAppointments">Appointments</label>
                        </div>
                        <div class="mode-item">
                          <input id="modeOrders" type="radio" name="mode" value="homeKitOrders"/>
                          <label class="inline-label" for="modeOrders">Home kit orders</label>
                        </div>
                      </div>
                    </div>
                  </div>
                
                  <script>
                    const statusEl = document.getElementById('status');
                    const loadUsersBtn = document.getElementById('loadUsers');
                    const submitBtn = document.getElementById('submit');
                    const userSelectEl = document.getElementById('userSelect');
                    const userMetaEl = document.getElementById('userMeta');
                    const userIdEl = document.getElementById('userId');
                    const modeAppointmentsEl = document.getElementById('modeAppointments');
                    const modeOrdersEl = document.getElementById('modeOrders');
                    const appointmentPanelEl = document.getElementById('appointmentPanel');
                    const orderPanelEl = document.getElementById('orderPanel');
                    const selectEl = document.getElementById('appointmentSelect');
                    const metaEl = document.getElementById('appointmentMeta');
                    const apptStatusEl = document.getElementById('appointmentStatus');
                    const updateStatusBtn = document.getElementById('updateStatus');
                    const apptStatusRowEl = document.getElementById('appointmentStatusRow');
                    const resultCardEl = document.getElementById('resultCard');
                    const orderSelectEl = document.getElementById('orderSelect');
                    const orderMetaEl = document.getElementById('orderMeta');
                    const orderStatusEl = document.getElementById('orderStatus');
                    const updateOrderStatusBtn = document.getElementById('updateOrderStatus');
                    const orderStatusRowEl = document.getElementById('orderStatusRow');
                    const initialUserId = (userIdEl && userIdEl.value) ? String(userIdEl.value).trim() : '';
                    let users = [];
                    let appointments = [];
                    let results = [];
                    let homeKitOrders = [];
                    let currentResultId = null;
                    let mode = 'appointments';
                
                    function setStatus(text, kind) {
                      statusEl.className = kind === 'error' ? 'error' : (kind === 'ok' ? 'ok' : 'muted');
                      statusEl.textContent = text || '';
                    }
                
                    function fmtUser(u) {
                      const first = u && u.firstName ? String(u.firstName) : '';
                      const last = u && u.lastName ? String(u.lastName) : '';
                      const name = (first + ' ' + last).trim();
                      return name ? `${u.id} - ${name}` : String(u.id);
                    }

                    function fmtAppointment(a) {
                      const clinic = a.clinic && a.clinic.name ? (' @ ' + a.clinic.name) : '';
                      return `#${a.id} - ${a.appointmentDate} - ${a.reason}${clinic} (${a.status})`;
                    }
                
                    function normalizeLocalDateTime(dtLocal) {
                      if (!dtLocal) return null;
                      if (dtLocal.length === 16) return dtLocal + ':00';
                      return dtLocal;
                    }
                
                    function setEnabledAfterSelection(enabled) {
                      submitBtn.disabled = !enabled;
                      document.getElementById('resultDate').disabled = !enabled;
                      document.getElementById('notes').disabled = !enabled;
                      document.getElementById('result').disabled = !enabled;
                      document.getElementById('imageFile').disabled = !enabled;
                      apptStatusEl.disabled = !enabled;
                      updateStatusBtn.disabled = !enabled;
                    }
                
                    function showStep3(show) {
                      if (mode !== 'appointments') {
                        apptStatusRowEl.style.display = 'none';
                        resultCardEl.style.display = 'none';
                        return;
                      }
                      apptStatusRowEl.style.display = show ? 'flex' : 'none';
                      resultCardEl.style.display = show ? 'block' : 'none';
                    }

                    function setOrderControlsEnabled(enabled) {
                      orderStatusEl.disabled = !enabled;
                      updateOrderStatusBtn.disabled = !enabled;
                    }

                    function fmtOrder(o) {
                      const kitName = o && o.homeKit && o.homeKit.name ? String(o.homeKit.name) : 'Home kit';
                      const createdAt = o && o.createdAt ? String(o.createdAt) : '';
                      const status = o && o.status ? String(o.status) : '';
                      return `#${o.id} - ${createdAt} - ${kitName} (${status})`;
                    }

                    function applyMode(nextMode) {
                      mode = nextMode === 'homeKitOrders' ? 'homeKitOrders' : 'appointments';
                      appointmentPanelEl.style.display = mode === 'appointments' ? 'block' : 'none';
                      orderPanelEl.style.display = mode === 'homeKitOrders' ? 'block' : 'none';
                      showStep3(false);
                      setEnabledAfterSelection(false);
                      setOrderControlsEnabled(false);
                      orderStatusRowEl.style.display = 'none';
                      setStatus('', 'muted');

                      const userId = userIdEl.value ? String(userIdEl.value).trim() : '';
                      if (userId) {
                        if (mode === 'appointments') {
                          loadAppointmentsForUser(userId);
                        } else {
                          loadHomeKitOrdersForUser(userId);
                        }
                      }
                    }

                    function setReadOnlyForExistingResult(readOnly) {
                      document.getElementById('resultDate').disabled = readOnly;
                      document.getElementById('imageFile').disabled = readOnly;
                      document.getElementById('notes').readOnly = readOnly;
                      document.getElementById('result').readOnly = readOnly;
                    }

                    function setDefaultResultDate() {
                      const now = new Date();
                      const pad = (n) => String(n).padStart(2,'0');
                      const v = `${now.getFullYear()}-${pad(now.getMonth()+1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`;
                      document.getElementById('resultDate').value = v;
                    }

                    function toLocalInputValue(iso) {
                      if (!iso) return '';
                      const s = String(iso);
                      if (s.length >= 16) return s.substring(0, 16);
                      return s;
                    }

                    function parseIsoLocal(iso) {
                      if (!iso) return null;
                      const d = new Date(iso);
                      const t = d.getTime();
                      if (Number.isNaN(t)) return null;
                      return t;
                    }

                    function matchExistingResult(appointment) {
                      if (!appointment) return null;
                      const apptTime = parseIsoLocal(appointment.appointmentDate);
                      const apptClinicId = appointment.clinic && appointment.clinic.id != null ? String(appointment.clinic.id) : null;
                      for (const r of results) {
                        const rTime = parseIsoLocal(r.appointmentDate);
                        if (apptTime != null && rTime != null && apptTime !== rTime) continue;
                        if (apptTime == null && String(r.appointmentDate) !== String(appointment.appointmentDate)) continue;
                        const rClinicId = r.clinic && r.clinic.id != null ? String(r.clinic.id) : null;
                        if (apptClinicId !== rClinicId) continue;
                        return r;
                      }
                      return null;
                    }

                    function showExistingImage(r) {
                      const wrap = document.getElementById('existingImageWrap');
                      const img = document.getElementById('existingImage');
                      const meta = document.getElementById('existingImageMeta');
                      if (!r || !r.images) {
                        wrap.style.display = 'none';
                        img.removeAttribute('src');
                        meta.textContent = '';
                        return;
                      }
                      const contentType = r.imagesContentType || 'image/*';
                      img.src = `data:${contentType};base64,${r.images}`;
                      wrap.style.display = 'block';
                      const name = r.imagesFileName ? `File: ${r.imagesFileName}` : 'File: (unknown)';
                      meta.textContent = `${name} | Content-Type: ${contentType}`;
                    }
                
                    setDefaultResultDate();
                    setEnabledAfterSelection(false);
                    setReadOnlyForExistingResult(false);
                    showStep3(false);
                
                    async function loadUsers() {
                      setStatus('', 'muted');
                      userSelectEl.disabled = true;
                      userSelectEl.innerHTML = '<option value="">Loading users...</option>';
                      try {
                        const res = await fetch('/api/users');
                        const text = await res.text();
                        if (res.status === 204) {
                          users = [];
                        } else if (!res.ok) {
                          throw new Error(text || `HTTP ${res.status}`);
                        } else {
                          users = text ? JSON.parse(text) : [];
                        }

                        userSelectEl.innerHTML = '<option value="">Select a user...</option>';
                        users.forEach(u => {
                          const opt = document.createElement('option');
                          opt.value = String(u.id);
                          opt.textContent = fmtUser(u);
                          userSelectEl.appendChild(opt);
                        });

                        userSelectEl.disabled = false;
                        userMetaEl.textContent = '';
                        userIdEl.value = '';

                        selectEl.innerHTML = '<option value="">Select an appointment...</option>';
                        selectEl.disabled = true;
                        metaEl.textContent = '';
                        apptStatusEl.value = 'SCHEDULED';
                        setEnabledAfterSelection(false);
                        setReadOnlyForExistingResult(false);
                        setDefaultResultDate();
                        document.getElementById('notes').value = '';
                        document.getElementById('result').value = '';
                        showExistingImage(null);
                        orderSelectEl.innerHTML = '<option value="">Select an order...</option>';
                        orderSelectEl.disabled = true;
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                        showStep3(false);
                        currentResultId = null;

                        if (initialUserId) {
                          const match = users.find(u => String(u.id) === initialUserId);
                          if (match) {
                            userSelectEl.value = initialUserId;
                            userSelectEl.dispatchEvent(new Event('change'));
                          }
                        }
                      } catch (e) {
                        userSelectEl.innerHTML = '<option value="">Load users...</option>';
                        userSelectEl.disabled = true;
                        userMetaEl.textContent = '';
                        userIdEl.value = '';

                        selectEl.innerHTML = '<option value="">Select an appointment...</option>';
                        selectEl.disabled = true;
                        apptStatusEl.value = 'SCHEDULED';
                        setEnabledAfterSelection(false);
                        setReadOnlyForExistingResult(false);
                        showExistingImage(null);
                        orderSelectEl.innerHTML = '<option value="">Select an order...</option>';
                        orderSelectEl.disabled = true;
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                        showStep3(false);
                        currentResultId = null;
                        setStatus(String(e.message || e), 'error');
                      }
                    }

                    async function loadAppointmentsForUser(userId) {
                      setStatus('', 'muted');
                      selectEl.disabled = true;
                      selectEl.innerHTML = '<option value="">Loading appointments...</option>';
                      try {
                        const res = await fetch(`/api/appointments?userId=${encodeURIComponent(userId)}`);
                        const text = await res.text();
                        if (!res.ok) throw new Error(text || `HTTP ${res.status}`);
                        appointments = JSON.parse(text);

                        try {
                          const rRes = await fetch(`/api/results?userId=${encodeURIComponent(userId)}`);
                          const rText = await rRes.text();
                          if (rRes.ok) {
                            results = JSON.parse(rText);
                          } else {
                            results = [];
                          }
                        } catch (e) {
                          results = [];
                        }

                        selectEl.innerHTML = '<option value="">Select an appointment...</option>';
                        appointments.forEach(a => {
                          const opt = document.createElement('option');
                          opt.value = String(a.id);
                          const existing = matchExistingResult(a);
                          opt.textContent = existing ? `${fmtAppointment(a)} [result saved]` : fmtAppointment(a);
                          selectEl.appendChild(opt);
                        });
                        selectEl.disabled = false;
                        metaEl.textContent = '';
                        apptStatusEl.value = 'SCHEDULED';
                        setEnabledAfterSelection(false);
                        setReadOnlyForExistingResult(false);
                        setDefaultResultDate();
                        document.getElementById('notes').value = '';
                        document.getElementById('result').value = '';
                        showExistingImage(null);
                        showStep3(false);
                        currentResultId = null;
                      } catch (e) {
                        selectEl.innerHTML = '<option value="">Select an appointment...</option>';
                        selectEl.disabled = true;
                        apptStatusEl.value = 'SCHEDULED';
                        setEnabledAfterSelection(false);
                        setReadOnlyForExistingResult(false);
                        showExistingImage(null);
                        orderSelectEl.innerHTML = '<option value="">Select an order...</option>';
                        orderSelectEl.disabled = true;
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                        showStep3(false);
                        currentResultId = null;
                        setStatus(String(e.message || e), 'error');
                      }
                    }

                    async function loadHomeKitOrdersForUser(userId) {
                      setStatus('', 'muted');
                      orderSelectEl.disabled = true;
                      orderSelectEl.innerHTML = '<option value="">Loading orders...</option>';
                      try {
                        const res = await fetch(`/api/home-kit-orders?userId=${encodeURIComponent(userId)}`);
                        const text = await res.text();
                        if (!res.ok) throw new Error(text || `HTTP ${res.status}`);
                        homeKitOrders = text ? JSON.parse(text) : [];

                        orderSelectEl.innerHTML = '<option value="">Select an order...</option>';
                        homeKitOrders.forEach(o => {
                          const opt = document.createElement('option');
                          opt.value = String(o.id);
                          opt.textContent = fmtOrder(o);
                          orderSelectEl.appendChild(opt);
                        });
                        orderSelectEl.disabled = false;
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                      } catch (e) {
                        orderSelectEl.innerHTML = '<option value="">Select an order...</option>';
                        orderSelectEl.disabled = true;
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                        setStatus(String(e.message || e), 'error');
                      }
                    }

                    loadUsersBtn.addEventListener('click', loadUsers);

                    modeAppointmentsEl.addEventListener('change', () => {
                      if (modeAppointmentsEl.checked) {
                        applyMode('appointments');
                      }
                    });
                    modeOrdersEl.addEventListener('change', () => {
                      if (modeOrdersEl.checked) {
                        applyMode('homeKitOrders');
                      }
                    });

                    userSelectEl.addEventListener('change', async () => {
                      const userId = userSelectEl.value ? String(userSelectEl.value).trim() : '';
                      if (!userId) {
                        userMetaEl.textContent = '';
                        userIdEl.value = '';
                        selectEl.innerHTML = '<option value="">Select an appointment...</option>';
                        selectEl.disabled = true;
                        metaEl.textContent = '';
                        apptStatusEl.value = 'SCHEDULED';
                        setEnabledAfterSelection(false);
                        setReadOnlyForExistingResult(false);
                        setDefaultResultDate();
                        document.getElementById('notes').value = '';
                        document.getElementById('result').value = '';
                        showExistingImage(null);
                        orderSelectEl.innerHTML = '<option value="">Select an order...</option>';
                        orderSelectEl.disabled = true;
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                        showStep3(false);
                        currentResultId = null;
                        return;
                      }
                      userIdEl.value = userId;
                      const u = users.find(x => String(x.id) === userId);
                      if (u) {
                        userMetaEl.textContent = `Selected user: ${fmtUser(u)} | Email: ${u.email || ''}`;
                      } else {
                        userMetaEl.textContent = `Selected user: ${userId}`;
                      }
                      if (mode === 'appointments') {
                        await loadAppointmentsForUser(userId);
                      } else {
                        await loadHomeKitOrdersForUser(userId);
                      }
                    });
                
                    selectEl.addEventListener('change', () => {
                      if (mode !== 'appointments') return;
                      const id = Number(selectEl.value);
                      const a = appointments.find(x => x.id === id);
                      if (!a) {
                        metaEl.textContent = '';
                        apptStatusEl.value = 'SCHEDULED';
                        setEnabledAfterSelection(false);
                        setReadOnlyForExistingResult(false);
                        showExistingImage(null);
                        showStep3(false);
                        return;
                      }
                      const clinic = a.clinic && a.clinic.name ? a.clinic.name : 'No clinic';
                      metaEl.textContent = `Appointment date: ${a.appointmentDate} | Clinic: ${clinic} | Reason: ${a.reason} | Status: ${a.status || ''}`;
                      apptStatusEl.value = a.status || 'SCHEDULED';
                      setEnabledAfterSelection(true);
                      showStep3(true);

                      const existing = matchExistingResult(a);
                      if (existing) {
                        currentResultId = existing.id;
                        document.getElementById('resultDate').value = toLocalInputValue(existing.resultDate);
                        document.getElementById('notes').value = existing.notes || '';
                        document.getElementById('result').value = existing.result || '';
                        showExistingImage(existing);
                        submitBtn.disabled = false;
                        setReadOnlyForExistingResult(false);
                        setStatus(`Existing result loaded (id: ${existing.id}). Saving will update it.`, 'ok');
                      } else {
                        currentResultId = null;
                        setReadOnlyForExistingResult(false);
                        setDefaultResultDate();
                        document.getElementById('notes').value = '';
                        document.getElementById('result').value = '';
                        showExistingImage(null);
                      }
                    });

                    updateStatusBtn.addEventListener('click', async () => {
                      if (mode !== 'appointments') return;
                      setStatus('', 'muted');
                      const appointmentId = selectEl.value;
                      if (!appointmentId) {
                        setStatus('Please select an appointment', 'error');
                        return;
                      }
                      const statusValue = apptStatusEl.value;
                      updateStatusBtn.disabled = true;
                      try {
                        const url = `/api/appointments/status?appointmentId=${encodeURIComponent(appointmentId)}&status=${encodeURIComponent(statusValue)}`;
                        const res = await fetch(url, { method: 'POST' });
                        const text = await res.text();
                        if (!res.ok) throw new Error(text || `HTTP ${res.status}`);

                        const idx = appointments.findIndex(x => x.id === Number(appointmentId));
                        if (idx !== -1) {
                          appointments[idx].status = statusValue;
                        }
                        const opt = selectEl.querySelector(`option[value="${appointmentId}"]`);
                        if (opt && idx !== -1) {
                          opt.textContent = fmtAppointment(appointments[idx]);
                        }
                        setStatus('Appointment status updated', 'ok');
                      } catch (e) {
                        setStatus(String(e.message || e), 'error');
                      } finally {
                        updateStatusBtn.disabled = false;
                      }
                    });

                    orderSelectEl.addEventListener('change', () => {
                      if (mode !== 'homeKitOrders') return;
                      const id = Number(orderSelectEl.value);
                      const o = homeKitOrders.find(x => x.id === id);
                      if (!o) {
                        orderMetaEl.textContent = '';
                        orderStatusEl.value = 'PROCESSING';
                        setOrderControlsEnabled(false);
                        orderStatusRowEl.style.display = 'none';
                        return;
                      }
                      const kitName = o.homeKit && o.homeKit.name ? o.homeKit.name : 'Home kit';
                      const address = o.address ? o.address : '';
                      const createdAt = o.createdAt ? o.createdAt : '';
                      orderMetaEl.textContent = `Order date: ${createdAt} | Kit: ${kitName} | Address: ${address} | Status: ${o.status || ''}`;
                      orderStatusEl.value = o.status || 'PROCESSING';
                      setOrderControlsEnabled(true);
                      orderStatusRowEl.style.display = 'flex';
                    });

                    updateOrderStatusBtn.addEventListener('click', async () => {
                      if (mode !== 'homeKitOrders') return;
                      setStatus('', 'muted');
                      const orderId = orderSelectEl.value;
                      if (!orderId) {
                        setStatus('Please select an order', 'error');
                        return;
                      }
                      const statusValue = orderStatusEl.value;
                      updateOrderStatusBtn.disabled = true;
                      try {
                        const url = `/api/home-kit-orders/status?orderId=${encodeURIComponent(orderId)}&status=${encodeURIComponent(statusValue)}`;
                        const res = await fetch(url, { method: 'POST' });
                        const text = await res.text();
                        if (!res.ok) throw new Error(text || `HTTP ${res.status}`);

                        const idx = homeKitOrders.findIndex(x => x.id === Number(orderId));
                        if (idx !== -1) {
                          homeKitOrders[idx].status = statusValue;
                        }
                        const opt = orderSelectEl.querySelector(`option[value="${orderId}"]`);
                        if (opt && idx !== -1) {
                          opt.textContent = fmtOrder(homeKitOrders[idx]);
                        }
                        const o = idx !== -1 ? homeKitOrders[idx] : null;
                        if (o) {
                          const kitName = o.homeKit && o.homeKit.name ? o.homeKit.name : 'Home kit';
                          const address = o.address ? o.address : '';
                          const createdAt = o.createdAt ? o.createdAt : '';
                          orderMetaEl.textContent = `Order date: ${createdAt} | Kit: ${kitName} | Address: ${address} | Status: ${statusValue}`;
                        }
                        setStatus('Order status updated', 'ok');
                      } catch (e) {
                        setStatus(String(e.message || e), 'error');
                      } finally {
                        updateOrderStatusBtn.disabled = false;
                      }
                    });
                
                    async function fileToDataUrl(file) {
                      if (!file) return null;
                      return await new Promise((resolve, reject) => {
                        const r = new FileReader();
                        r.onload = () => resolve(r.result);
                        r.onerror = () => reject(new Error('Could not read image'));
                        r.readAsDataURL(file);
                      });
                    }
                
                    submitBtn.addEventListener('click', async () => {
                      setStatus('', 'muted');
                      const userId = userIdEl.value.trim();
                      const appointmentId = selectEl.value;
                      const resultDateRaw = document.getElementById('resultDate').value;
                      const notes = document.getElementById('notes').value;
                      const result = document.getElementById('result').value;
                      if (!userId) { setStatus('Please select a user', 'error'); return; }
                      if (!appointmentId) { setStatus('Please select an appointment', 'error'); return; }
                      if (!result || !result.trim()) { setStatus('Result is required', 'error'); return; }
                
                      const file = document.getElementById('imageFile').files[0];
                      let imageBase64 = null, imageContentType = null, imageFileName = null;
                      if (file) {
                        imageBase64 = await fileToDataUrl(file);
                        imageContentType = file.type || null;
                        imageFileName = file.name || null;
                      }
                
                      const payload = {
                        userId: Number(userId),
                        appointmentId: Number(appointmentId),
                        resultDate: normalizeLocalDateTime(resultDateRaw),
                        notes: notes || null,
                        result: result,
                        imageBase64,
                        imageContentType,
                        imageFileName
                      };
                
                      submitBtn.disabled = true;
                      try {
                        const isUpdate = currentResultId != null;
                        const url = isUpdate ? `/api/results/${encodeURIComponent(String(currentResultId))}` : '/api/results';
                        const method = isUpdate ? 'PUT' : 'POST';
                        const body = isUpdate
                          ? JSON.stringify({
                              resultDate: payload.resultDate,
                              notes: payload.notes,
                              result: payload.result,
                              imageBase64: payload.imageBase64,
                              imageContentType: payload.imageContentType,
                              imageFileName: payload.imageFileName
                            })
                          : JSON.stringify(payload);

                        const res = await fetch(url, {
                          method,
                          headers: {'Content-Type':'application/json'},
                          body
                        });
                        const text = await res.text();
                        if (!res.ok) throw new Error(text || `HTTP ${res.status}`);

                        let savedObj = null;
                        try { savedObj = text ? JSON.parse(text) : null; } catch (e) { savedObj = null; }
                        if (savedObj && savedObj.id != null) {
                          currentResultId = savedObj.id;
                          const idxR = results.findIndex(r => String(r.id) === String(savedObj.id));
                          if (idxR !== -1) {
                            results[idxR] = savedObj;
                          } else {
                            results.push(savedObj);
                          }
                          showExistingImage(savedObj);
                        }
                
                        const idx = appointments.findIndex(x => x.id === Number(appointmentId));
                        if (idx !== -1) {
                          appointments[idx].status = 'COMPLETED';
                        }
                        apptStatusEl.value = 'COMPLETED';
                        const opt = selectEl.querySelector(`option[value="${appointmentId}"]`);
                        if (opt && idx !== -1) {
                          const existingNow = matchExistingResult(appointments[idx]);
                          opt.textContent = existingNow ? `${fmtAppointment(appointments[idx])} [result saved]` : fmtAppointment(appointments[idx]);
                        }
                        setStatus(currentResultId != null ? 'Result saved' : (text || 'Saved'), 'ok');
                      } catch (e) {
                        setStatus(String(e.message || e), 'error');
                      } finally {
                        submitBtn.disabled = false;
                      }
                    });

                    loadUsers();
                  </script>
                </body>
                </html>
                """;
        return template.replace("__USER_ID__", userIdValue);
    }

    public static void main(String[] args) throws Exception {
        String backend = "http://localhost:8080";
        Long userId = null;
        String host = "localhost";
        int port = 3001;
        for (String arg : args) {
            if (arg.startsWith("--backendBaseUrl=")) {
                backend = arg.substring("--backendBaseUrl=".length());
            } else if (arg.startsWith("--backendUrl=")) {
                backend = arg.substring("--backendUrl=".length());
            } else if (arg.startsWith("--userId=")) {
                userId = Long.parseLong(arg.substring("--userId=".length()));
            } else if (arg.startsWith("--host=")) {
                host = arg.substring("--host=".length());
            } else if (arg.startsWith("--port=")) {
                port = Integer.parseInt(arg.substring("--port=".length()));
            }
        }
        new ResultEntryBrowser(backend).start(userId, host, port);
    }
}
