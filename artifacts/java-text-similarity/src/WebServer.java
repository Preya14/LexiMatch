import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebServer {
    public static void main(String[] args) throws IOException {
        String rawPort = System.getenv("PORT");
        if (rawPort == null || rawPort.isBlank()) {
            throw new IllegalStateException("PORT environment variable is required");
        }

        int port = Integer.parseInt(rawPort);
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/compare", WebServer::handleCompare);
        server.createContext("/", WebServer::handleHome);
        server.setExecutor(null);
        server.start();
        System.out.println("Java Text Similarity Checker running on port " + port);
    }

    private static void handleHome(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain", "Method not allowed");
            return;
        }

        send(exchange, 200, "text/html; charset=utf-8", page());
    }

    private static void handleCompare(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = parseForm(body);
        SimilarityResult result = compare(form.getOrDefault("text1", ""), form.getOrDefault("text2", ""));
        send(exchange, 200, "application/json; charset=utf-8", result.toJson());
    }

    private static SimilarityResult compare(String firstText, String secondText) {
        String cleanText1 = Preprocessor.cleanText(firstText);
        String cleanText2 = Preprocessor.cleanText(secondText);
        String[] words1 = Preprocessor.toWords(cleanText1);
        String[] words2 = Preprocessor.toWords(cleanText2);
        List<String> lcs = LCS.findLCS(words1, words2);
        double similarity = LCS.similarity(words1, words2, lcs.size());
        return new SimilarityResult(cleanText1, cleanText2, lcs, similarity);
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> values = new HashMap<>();
        if (body == null || body.isEmpty()) {
            return values;
        }

        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            String key = decode(parts[0]);
            String value = parts.length > 1 ? decode(parts[1]) : "";
            values.put(key, value);
        }

        return values;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static void send(HttpExchange exchange, int status, String contentType, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> escaped.append("\\\\");
                case '"' -> escaped.append("\\\"");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> escaped.append(c);
            }
        }
        return escaped.toString();
    }

    private static String jsonArray(List<String> values) {
        List<String> escaped = new ArrayList<>();
        for (String value : values) {
            escaped.add("\"" + escapeJson(value) + "\"");
        }
        return "[" + String.join(",", escaped) + "]";
    }

    private static String page() {
        return """
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Java Text Similarity Checker</title>
  <style>
    :root { color-scheme: light; font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; background: #f3f0e8; color: #17212b; }
    * { box-sizing: border-box; }
    body { margin: 0; min-height: 100vh; background: radial-gradient(circle at top left, rgba(255, 180, 80, .35), transparent 34rem), linear-gradient(135deg, #fff8ec 0%, #e9f2ff 100%); }
    main { width: min(1120px, calc(100% - 32px)); margin: 0 auto; padding: 48px 0; }
    .hero { display: grid; grid-template-columns: 1.05fr .95fr; gap: 28px; align-items: stretch; }
    .panel { border: 1px solid rgba(23, 33, 43, .12); border-radius: 28px; background: rgba(255, 255, 255, .72); box-shadow: 0 24px 70px rgba(27, 54, 93, .14); backdrop-filter: blur(20px); }
    .intro { padding: 38px; display: flex; flex-direction: column; justify-content: space-between; min-height: 430px; }
    .eyebrow { display: inline-flex; width: fit-content; gap: 8px; align-items: center; border: 1px solid rgba(13, 92, 145, .18); background: rgba(13, 92, 145, .08); color: #0d5c91; border-radius: 999px; padding: 8px 12px; font-size: 13px; font-weight: 700; letter-spacing: .02em; }
    h1 { margin: 22px 0 16px; font-size: clamp(38px, 6vw, 72px); line-height: .92; letter-spacing: -.07em; }
    p { color: #526071; font-size: 17px; line-height: 1.7; margin: 0; }
    .meta { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 28px; }
    .pill { border-radius: 999px; padding: 10px 13px; background: #17212b; color: #fff8ec; font-size: 13px; font-weight: 700; }
    .tool { padding: 26px; }
    label { display: block; font-size: 13px; font-weight: 800; letter-spacing: .03em; text-transform: uppercase; color: #344256; margin: 0 0 9px; }
    textarea { width: 100%; min-height: 146px; resize: vertical; border: 1px solid rgba(23, 33, 43, .16); border-radius: 18px; padding: 16px; background: rgba(255,255,255,.84); color: #17212b; font: inherit; line-height: 1.5; outline: none; transition: border .2s, box-shadow .2s, transform .2s; }
    textarea:focus { border-color: #0d5c91; box-shadow: 0 0 0 5px rgba(13, 92, 145, .12); }
    .field + .field { margin-top: 18px; }
    button { width: 100%; border: 0; border-radius: 18px; margin-top: 20px; padding: 16px 18px; background: linear-gradient(135deg, #17212b, #0d5c91); color: white; font: inherit; font-weight: 800; cursor: pointer; box-shadow: 0 18px 38px rgba(13, 92, 145, .25); transition: transform .18s, box-shadow .18s; }
    button:hover { transform: translateY(-2px); box-shadow: 0 22px 46px rgba(13, 92, 145, .32); }
    button:disabled { opacity: .7; cursor: wait; transform: none; }
    .results { margin-top: 28px; display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
    .results[hidden] { display: none; }
    .card { padding: 18px; border-radius: 22px; background: rgba(255,255,255,.68); border: 1px solid rgba(23,33,43,.11); }
    .card strong { display: block; font-size: 13px; color: #526071; margin-bottom: 8px; }
    .big { font-size: 34px; font-weight: 900; letter-spacing: -.04em; color: #0d5c91; }
    .wide { grid-column: 1 / -1; }
    .words { display: flex; flex-wrap: wrap; gap: 8px; min-height: 34px; }
    .word { border-radius: 999px; background: #fff0d4; color: #865300; padding: 7px 10px; font-size: 13px; font-weight: 800; }
    .empty { color: #7a8491; font-style: italic; }
    pre { white-space: pre-wrap; word-break: break-word; margin: 0; color: #344256; line-height: 1.55; }
    footer { margin-top: 28px; color: #647184; font-size: 13px; text-align: center; }
    @media (max-width: 860px) { .hero { grid-template-columns: 1fr; } .intro { min-height: auto; } .results { grid-template-columns: 1fr; } }
  </style>
</head>
<body>
  <main>
    <section class="hero">
      <div class="panel intro">
        <div>
          <span class="eyebrow">Java LCS Project</span>
          <h1>Text Similarity Checker</h1>
          <p>Paste two passages and this Java program cleans the text, finds the longest common subsequence of words, and calculates a similarity percentage.</p>
        </div>
        <div class="meta">
          <span class="pill">Preprocessor.java</span>
          <span class="pill">LCS.java</span>
          <span class="pill">FileHandler.java</span>
          <span class="pill">Main.java</span>
        </div>
      </div>
      <form class="panel tool" id="compareForm">
        <div class="field">
          <label for="text1">First text</label>
          <textarea id="text1" name="text1" required>The quick brown fox jumps over the lazy dog</textarea>
        </div>
        <div class="field">
          <label for="text2">Second text</label>
          <textarea id="text2" name="text2" required>A quick brown dog jumps over a fox</textarea>
        </div>
        <button id="submitButton" type="submit">Compare Texts</button>
      </form>
    </section>

    <section class="results" id="results" hidden>
      <div class="card">
        <strong>Similarity</strong>
        <div class="big" id="similarity">0%</div>
      </div>
      <div class="card">
        <strong>LCS word count</strong>
        <div class="big" id="lcsCount">0</div>
      </div>
      <div class="card">
        <strong>Status</strong>
        <div class="big" id="status">Ready</div>
      </div>
      <div class="card wide">
        <strong>LCS words</strong>
        <div class="words" id="lcsWords"></div>
      </div>
      <div class="card wide">
        <strong>Cleaned text 1</strong>
        <pre id="cleanText1"></pre>
      </div>
      <div class="card wide">
        <strong>Cleaned text 2</strong>
        <pre id="cleanText2"></pre>
      </div>
    </section>
    <footer>Share this project link with anyone to run the Java similarity checker in their browser.</footer>
  </main>
  <script>
    const form = document.getElementById('compareForm');
    const results = document.getElementById('results');
    const button = document.getElementById('submitButton');

    form.addEventListener('submit', async (event) => {
      event.preventDefault();
      button.disabled = true;
      button.textContent = 'Comparing...';

      try {
        const response = await fetch('compare', {
          method: 'POST',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
          body: new URLSearchParams(new FormData(form))
        });

        if (!response.ok) {
          throw new Error('Comparison failed');
        }

        const data = await response.json();
        document.getElementById('similarity').textContent = data.similarity.toFixed(2) + '%';
        document.getElementById('lcsCount').textContent = data.lcs.length;
        document.getElementById('status').textContent = 'Done';
        document.getElementById('cleanText1').textContent = data.cleanText1 || '(empty)';
        document.getElementById('cleanText2').textContent = data.cleanText2 || '(empty)';

        const words = document.getElementById('lcsWords');
        words.innerHTML = '';
        if (data.lcs.length === 0) {
          const empty = document.createElement('span');
          empty.className = 'empty';
          empty.textContent = 'No common sequence found';
          words.appendChild(empty);
        } else {
          data.lcs.forEach((word) => {
            const tag = document.createElement('span');
            tag.className = 'word';
            tag.textContent = word;
            words.appendChild(tag);
          });
        }

        results.hidden = false;
        results.scrollIntoView({ behavior: 'smooth', block: 'start' });
      } catch (error) {
        alert(error.message);
      } finally {
        button.disabled = false;
        button.textContent = 'Compare Texts';
      }
    });
  </script>
</body>
</html>
""";
    }

    private record SimilarityResult(String cleanText1, String cleanText2, List<String> lcs, double similarity) {
        String toJson() {
            return "{"
                + "\"cleanText1\":\"" + escapeJson(cleanText1) + "\","
                + "\"cleanText2\":\"" + escapeJson(cleanText2) + "\","
                + "\"lcs\":" + jsonArray(lcs) + ","
                + "\"similarity\":" + similarity
                + "}";
        }
    }
}
