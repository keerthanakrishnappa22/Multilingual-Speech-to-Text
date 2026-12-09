from fastapi import FastAPI, UploadFile, File
import whisper
import shutil
import os
import tempfile

app = FastAPI()

print("Loading Whisper AI model...")
model = whisper.load_model("base")
print("Whisper model loaded successfully!")

@app.get("/")
def home():
    return {"message": "Speech-to-Text API is running!"}


@app.post("/transcribe")
async def transcribe_audio(file: UploadFile = File(...)):

    suffix = os.path.splitext(file.filename)[1] or ".wav"
    temp_path = None

    try:
        with tempfile.NamedTemporaryFile(
            delete=False, suffix=suffix
        ) as temp:
            shutil.copyfileobj(file.file, temp)
            temp_path = temp.name

        result = model.transcribe(temp_path)

        return {
            "language": result["language"],
            "transcribedText": result["text"]
        }

    except Exception as e:
        return {"error": str(e)}

    finally:
        if temp_path and os.path.exists(temp_path):
            os.remove(temp_path)