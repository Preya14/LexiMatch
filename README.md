# 🔍 LexiMatch — Java LCS Plagiarism & Text Similarity Checker

![Java](https://img.shields.io/badge/Java-17-3b719f?style=flat-square&logo=openjdk&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Alpine-5b9bd5?style=flat-square&logo=docker&logoColor=white)
![Render](https://img.shields.io/badge/Hosted_on-Render-4a7c59?style=flat-square&logo=render&logoColor=white)
![Algorithm](https://img.shields.io/badge/Algorithm-Dynamic_Programming_LCS-d99b26?style=flat-square)

A lightweight full-stack web application powered by a pure Java HTTP backend that calculates text, code, and document similarity using the **Longest Common Subsequence (LCS)** dynamic programming algorithm. Originally built as an interactive console utility (`Main.java`) and upgraded with a zero-framework web server (`WebServer.java`) supporting direct text comparison, single-file uploads, and multi-file pairwise batch analysis.

🌐 **Live Demo:** [https://leximatch.onrender.com](https://leximatch.onrender.com)

---

## ✨ Features

- **LCS Dynamic Programming Engine:** Computes exact common word sequences and percentage similarity between passages or source files.
- **Single-File Upload Support:** Upload `.txt`, `.java`, `.py`, `.c`, `.cpp`, `.js`, `.ts`, `.md`, or `.csv` files directly into either input panel using the browser's `FileReader` API.
- **Multi-File Pairwise Batch Comparison:** Select two or more files at once to automatically compare every unique pair and view results in a structured similarity table.
- **Smart Text Preprocessing:** Normalizes case, handles line breaks and punctuation cleanly without merging adjacent words, and displays cleaned text alongside matched LCS tokens.
- **Zero-Framework Java Web Server:** Uses Java's built-in `com.sun.net.httpserver.HttpServer`—no Spring Boot, Tomcat, or external backend dependencies required.
- **Dual Mode Execution:** Run either as a web application (`WebServer.java`) or as an interactive terminal tool (`Main.java`).

---

## 🛠️ Tech Stack

- **Backend:** Java 17 (`com.sun.net.httpserver.HttpServer`, Dynamic Programming LCS Engine, Text Preprocessor)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (`FileReader` API, `Fetch` API)
- **Deployment:** Docker (`eclipse-temurin:17-jdk-alpine`), Render

---

## 📂 Project Structure

```text
LexiMatch/
├── artifacts/
│   └── java-text-similarity/
│       ├── src/
│       │   ├── WebServer.java      # HTTP server, REST endpoint (/compare), and web UI
│       │   ├── Preprocessor.java   # Text normalization and word tokenization
│       │   ├── LCS.java            # Longest Common Subsequence DP algorithm
│       │   ├── Main.java           # Console-based interactive entry point
│       │   └── FileHandler.java    # Local file reading utilities for CLI mode
│       ├── Dockerfile              # Alpine Linux JDK 17 container configuration
│       └── package.json            # Local development scripts
├── .gitattributes                  # Linguist configuration for repository language stats
├── .gitignore                      # Excludes build outputs and temporary files
└── README.md                       # Project documentation
```

---

## 💻 Running Locally

### Prerequisites
- **Java Development Kit (JDK) 17** or higher installed and configured in your system `PATH`.

### 1. Clone the Repository
```bash
git clone [https://github.com/Preya14/LexiMatch.git](https://github.com/Preya14/LexiMatch.git)
cd LexiMatch/artifacts/java-text-similarity
```

### 2. Start the Web Application
Set the `PORT` environment variable, compile the Java source files, and run `WebServer`:

**Windows (PowerShell):**
```powershell
$env:PORT=8080; javac -d build src/*.java; java -cp build WebServer
```

**macOS / Linux:**
```bash
PORT=8080 javac -d build src/*.java && java -cp build WebServer
```

Open **`http://localhost:8080`** in your browser to use the web interface.

### 3. Run the Console Version (Optional)
```bash
javac -d build src/*.java
java -cp build Main
```

---

## 🚀 Deployment (Render)

1. Push this repository to GitHub (`Preya14/LexiMatch`).
2. Create a new **Web Service** on [Render](https://render.com) connected to the repository.
3. Configure the service:
   - **Root Directory:** `artifacts/java-text-similarity`
   - **Runtime:** `Docker`
   - **Instance Type:** `Free`
4. Deploy—Render automatically builds the Docker image and injects the `PORT` environment variable at runtime.

---

## 👩‍💻 Author

**Preya Gajjar**  
[GitHub](https://github.com/Preya14) • [LinkedIn](https://www.linkedin.com/in/preya-gajjar-56733b327/)
