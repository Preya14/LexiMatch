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
        System.out.println("Java Plagiarism Similarity Checker running on port " + port);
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
  <title>LexiMatch — Plagiarism Similarity Checker</title>
  <style>
    :root { color-scheme: light; font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; background: #f3f0e8; color: #17212b; }
    * { box-sizing: border-box; }
    body { margin: 0; min-height: 100vh; background: radial-gradient(circle at top left, rgba(255, 180, 80, .35), transparent 34rem), linear-gradient(135deg, #fff8ec 0%, #e9f2ff 100%); }
    main { width: min(1120px, calc(100% - 32px)); margin: 0 auto; padding: 48px 0; }
    .hero { display: grid; grid-template-columns: 1.05fr .95fr; gap: 28px; align-items: stretch; }
    .panel { border: 1px solid rgba(23, 33, 43, .12); border-radius: 28px; background: rgba(255, 255, 255, .72); box-shadow: 0 24px 70px rgba(27, 54, 93, .14); backdrop-filter: blur(20px); }
    .intro { padding: 38px; display: flex; flex-direction: column; justify-content: space-between; min-height: 430px; }
    h1 { margin: 12px 0 16px; font-size: clamp(38px, 6vw, 72px); line-height: .92; letter-spacing: -.07em; }
    h2 { margin: 0 0 8px; font-size: 22px; letter-spacing: -.03em; }
    p { color: #526071; font-size: 17px; line-height: 1.7; margin: 0; }
    .tool { padding: 26px; }
    .label-row { display: flex; justify-content: space-between; align-items: center; gap: 10px; margin: 0 0 9px; }
    label { display: block; font-size: 13px; font-weight: 800; letter-spacing: .03em; text-transform: uppercase; color: #344256; margin: 0; }
    .file-btn { display: inline-flex; align-items: center; gap: 6px; padding: 5px 11px; border-radius: 999px; border: 1px solid rgba(13, 92, 145, .24); background: rgba(13, 92, 145, .08); color: #0d5c91; font-size: 12px; font-weight: 700; cursor: pointer; text-transform: none; letter-spacing: 0; transition: background .15s; }
    .file-btn:hover { background: rgba(13, 92, 145, .16); }
    .file-name { font-size: 12px; color: #647184; margin-left: 6px; max-width: 140px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    input[type="file"].hidden-input { display: none; }
    textarea { width: 100%; min-height: 146px; resize: vertical; border: 1px solid rgba(23, 33, 43, .16); border-radius: 18px; padding: 16px; background: rgba(255,255,255,.84); color: #17212b; font: inherit; line-height: 1.5; outline: none; transition: border .2s, box-shadow .2s, transform .2s; }
    textarea:focus { border-color: #0d5c91; box-shadow: 0 0 0 5px rgba(13, 92, 145, .12); }
    .field + .field { margin-top: 18px; }
    button { width: 100%; border: 0; border-radius: 18px; margin-top: 20px; padding: 16px 18px; background: linear-gradient(135deg, #17212b, #0d5c91); color: white; font: inherit; font-weight: 800; cursor: pointer; box-shadow: 0 18px 38px rgba(13, 92, 145, .25); transition: transform .18s, box-shadow .18s; }
    button:hover { transform: translateY(-2px); box-shadow: 0 22px 46px rgba(13, 92, 145, .32); }
    button:disabled { opacity: .7; cursor: wait; transform: none; }
    .batch-box { margin-top: 24px; padding-top: 20px; border-top: 1px solid rgba(23, 33, 43, .12); }
    .batch-box p { font-size: 14px; margin-bottom: 12px; }
    .batch-controls { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
    .batch-controls input[type="file"] { font: inherit; font-size: 13px; color: #344256; }
    .batch-btn { width: auto; margin-top: 0; padding: 10px 16px; border-radius: 14px; font-size: 14px; }
    .results { margin-top: 28px; display: grid; grid-template-columns: repeat(2, 1fr); gap: 14px; }
    .results[hidden] { display: none; }
    .card { padding: 18px; border-radius: 22px; background: rgba(255,255,255,.68); border: 1px solid rgba(23,33,43,.11); }
    .card strong { display: block; font-size: 13px; color: #526071; margin-bottom: 8px; }
    .big { font-size: 34px; font-weight: 900; letter-spacing: -.04em; color: #0d5c91; }
    .wide { grid-column: 1 / -1; }
    .words { display: flex; flex-wrap: wrap; gap: 8px; min-height: 34px; }
    .word { border-radius: 999px; background: #fff0d4; color: #865300; padding: 7px 10px; font-size: 13px; font-weight: 800; }
    .empty { color: #7a8491; font-style: italic; }
    pre { white-space: pre-wrap; word-break: break-word; margin: 0; color: #344256; line-height: 1.55; }
    table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 14px; }
    th, td { text-align: left; padding: 10px 12px; border-bottom: 1px solid rgba(23, 33, 43, .1); }
    th { font-size: 12px; text-transform: uppercase; letter-spacing: .04em; color: #526071; }
    td.score { font-weight: 800; color: #0d5c91; }
    @media (max-width: 860px) { .hero { grid-template-columns: 1fr; } .intro { min-height: auto; } .results { grid-template-columns: 1fr; } }
  </style>
</head>
<body>
  <main>
    <section class="hero">
      <div class="panel intro">
        <div>
          <h1>Plagiarism Similarity Checker</h1>
          <p>Paste two passages or upload text files—this Java program cleans the text, finds the longest common subsequence of words, and calculates a similarity percentage.</p>
        </div>

        <div class="batch-box">
          <h2>Multi-File Comparison</h2>
          <p>Select 2 or more text files to compare every pair automatically.</p>
          <div class="batch-controls">
            <input type="file" id="multiFiles" multiple accept=".txt,.java,.py,.c,.cpp,.js,.ts,.md,.csv">
            <button type="button" class="batch-btn" id="batchButton">Compare All Files</button>
          </div>
        </div>
      </div>

      <form class="panel tool" id="compareForm">
        <div class="field">
          <div class="label-row">
            <label for="text1">First text</label>
            <div style="display:flex;align-items:center;">
              <label class="file-btn" for="file1">Upload file</label>
              <span class="file-name" id="file1Name"></span>
              <input class="hidden-input" type="file" id="file1" accept=".txt,.java,.py,.c,.cpp,.js,.ts,.md,.csv">
            </div>
          </div>
          <textarea id="text1" name="text1" required>The quick brown fox jumps over the lazy dog</textarea>
        </div>
        <div class="field">
          <div class="label-row">
            <label for="text2">Second text</label>
            <div style="display:flex;align-items:center;">
              <label class="file-btn" for="file2">Upload file</label>
              <span class="file-name" id="file2Name"></span>
              <input class="hidden-input" type="file" id="file2" accept=".txt,.java,.py,.c,.cpp,.js,.ts,.md,.csv">
            </div>
          </div>
          <textarea id="text2" name="text2" required>A quick brown dog jumps over a fox</textarea>
        </div>
        <button id="submitButton" type="submit">Compare Texts</button>
      </form>
    </section>

    <section class="results" id="batchSection" hidden>
      <div class="card wide">
        <strong>Multi-File Pairwise Similarity Results</strong>
        <table>
          <thead>
            <tr>
              <th>File A</th>
              <th>File B</th>
              <th>LCS Words</th>
              <th>Similarity</th>
            </tr>
          </thead>
          <tbody id="batchResultsBody"></tbody>
        </table>
      </div>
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
  </main>
  <script>
    const form = document.getElementById('compareForm');
    const results = document.getElementById('results');
    const button = document.getElementById('submitButton');

    function bindFileUpload(inputId, textareaId, labelId) {
      document.getElementById(inputId).addEventListener('change', (event) => {
        const file = event.target.files[0];
        if (!file) return;
        document.getElementById(labelId).textContent = file.name;
        const reader = new FileReader();
        reader.onload = (e) => {
          document.getElementById(textareaId).value = e.target.result;
        };
        reader.readAsText(file);
      });
    }

    bindFileUpload('file1', 'text1', 'file1Name');
    bindFileUpload('file2', 'text2', 'file2Name');

    async function runComparison(text1, text2) {
      const params = new URLSearchParams();
      params.append('text1', text1);
      params.append('text2', text2);

      const response = await fetch('compare', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params
      });

      if (!response.ok) {
        throw new Error('Comparison failed');
      }
      return response.json();
    }

    form.addEventListener('submit', async (event) => {
      event.preventDefault();
      button.disabled = true;
      button.textContent = 'Comparing...';

      try {
        const data = await runComparison(
          document.getElementById('text1').value,
          document.getElementById('text2').value
        );

        document.getElementById('similarity').textContent = data.similarity.toFixed(2) + '%';
        document.getElementById('lcsCount').textContent = data.lcs.length;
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

    document.getElementById('batchButton').addEventListener('click', async () => {
      const files = Array.from(document.getElementById('multiFiles').files);
      if (files.length < 2) {
        alert('Please select at least 2 files to compare.');
        return;
      }

      const batchBtn = document.getElementById('batchButton');
      batchBtn.disabled = true;
      batchBtn.textContent = 'Comparing...';

      try {
        const loadedFiles = await Promise.all(
          files.map(
            (file) =>
              new Promise((resolve, reject) => {
                const reader = new FileReader();
                reader.onload = () => resolve({ name: file.name, content: reader.result });
                reader.onerror = () => reject(new Error('Failed to read ' + file.name));
                reader.readAsText(file);
              })
          )
        );

        const tbody = document.getElementById('batchResultsBody');
        tbody.innerHTML = '';

        for (let i = 0; i < loadedFiles.length; i++) {
          for (let j = i + 1; j < loadedFiles.length; j++) {
            const data = await runComparison(loadedFiles[i].content, loadedFiles[j].content);
            const row = document.createElement('tr');
            row.innerHTML =
              '<td>' + loadedFiles[i].name + '</td>' +
              '<td>' + loadedFiles[j].name + '</td>' +
              '<td>' + data.lcs.length + '</td>' +
              '<td class="score">' + data.similarity.toFixed(2) + '%</td>';
            tbody.appendChild(row);
          }
        }

        const batchSection = document.getElementById('batchSection');
        batchSection.hidden = false;
        batchSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
      } catch (error) {
        alert(error.message);
      } finally {
        batchBtn.disabled = false;
        batchBtn.textContent = 'Compare All Files';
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