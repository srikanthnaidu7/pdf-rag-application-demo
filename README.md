# PDF RAG with Spring Boot, Ollama, and Firestore

This beginner project lets you upload one PDF and ask questions about it. It uses **Ollama on your computer**, so it does not need an OpenAI API key or OpenAI API credits. Firestore remains the cloud database that stores the PDF chunks and their vector embeddings.

## What happens

```text
PDF document
    |
    v
Extract text and split into chunks
    |
    v
Ollama embedding model (local)
    |
    v
Store chunks + vectors in Firestore

User question
    |
    v
Ollama query embedding (local)
    |
    v
Firestore vector search (top 3)
    |
    v
Ollama chat model (local answer)
```

## Step 1: Install requirements

You need:

- Java 17 or newer
- Maven 3.9 or newer
- Ollama installed on your computer
- A Firebase project with Cloud Firestore enabled in **Native mode**

You do **not** need an OpenAI API key or OpenAI credits.

## Step 2: Install Ollama and download models

1. Download and install Ollama from [ollama.com/download](https://ollama.com/download).
2. Open a terminal and run these commands:

```bash
ollama pull all-minilm
```

`all-minilm` creates the vectors used for search. Your existing `qwen3.5-64k:latest` model writes the final answer. The embedding model download is small (about 46 MB).

3. Confirm that both models are available:

```bash
ollama list
```

4. Confirm that Ollama is running locally:

```bash
curl http://localhost:11434/api/tags
```

If that command cannot connect, open the Ollama desktop app. On systems where it does not start automatically, run this command in a separate terminal:

```bash
ollama serve
```

## Step 3: Create the Firebase service-account file

1. Open the [Firebase console](https://console.firebase.google.com/).
2. Create a project, then create a Cloud Firestore database in **Native mode**.
3. Open **Project settings** > **Service accounts**.
4. Click **Generate new private key** and download the JSON file.
5. Rename it to `firebase-service-account.json` and place it beside `pom.xml`.

Do not commit this file. It is already included in `.gitignore`.

## Step 4: Create the Firestore vector index

The local `all-minilm` model used by this project creates **384-dimensional** embeddings. The Firestore vector index must use the same number.

In Google Cloud Console:

1. Open **Firestore Database** > **Indexes** > **Manual**.
2. Click **Create index** > **Create vector index**.
3. Set **Collection ID** to `ollamaRagChunks`.
4. Set **Field path** to `embedding`.
5. Set **Dimensions** to `384` and create the index.
6. Wait until the index status is ready.

The equivalent Google Cloud CLI command is:

```bash
gcloud firestore indexes composite create \
  --collection-group=ollamaRagChunks \
  --query-scope=COLLECTION \
  --field-config='field-path=embedding,vector-config={"dimension":"384","flat":"{}"}' \
  --database='(default)'
```

## Step 5: Start the Spring Boot application

From the project folder:

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080), upload a PDF, and ask a question.

## API-only version

Upload one PDF:

```bash
curl -X POST http://localhost:8080/api/documents \
  -F "file=@/full/path/to/your-file.pdf"
```

Ask a question:

```bash
curl -X POST http://localhost:8080/api/questions \
  -H "Content-Type: application/json" \
  -d '{"question":"What is the main topic?"}'
```

The answer JSON also contains the three retrieved PDF chunks in `sources`. This lets you see the PDF text used to generate the answer.

## Important beginner notes

- This works with text-based PDFs. A scanned PDF needs OCR first.
- The first question can be slower because Ollama loads the local model into memory.
- Uploading the same PDF twice creates duplicate chunks. For a real app, add document IDs and deletion.
- This example stores vectors in Firebase/Firestore, so Firebase credentials and a Firestore database are still required.
