let mediaRecorder;
let audioChunks = [];

const startBtn = document.getElementById("startBtn");
const stopBtn = document.getElementById("stopBtn");
const statusText = document.getElementById("status");

async function startRecording() {

    try {

        const stream = await navigator.mediaDevices.getUserMedia({
            audio: true
        });

        audioChunks = [];

        mediaRecorder = new MediaRecorder(stream);

        mediaRecorder.ondataavailable = function(event) {
            if (event.data.size > 0) {
                audioChunks.push(event.data);
            }
        };

        mediaRecorder.onstop = async function() {

            const audioBlob = new Blob(audioChunks, {
                type: mediaRecorder.mimeType
            });

            const audioFile = new File(
                [audioBlob],
                "recording.webm",
                { type: mediaRecorder.mimeType }
            );

            stream.getTracks().forEach(track => track.stop());

            await sendAudio(audioFile);
        };

        mediaRecorder.start();

        startBtn.disabled = true;
        stopBtn.disabled = false;

        statusText.innerText = "Status: Recording...";

    } catch (error) {

        alert("Microphone access failed: " + error.message);

    }
}


function stopRecording() {

    if (mediaRecorder && mediaRecorder.state === "recording") {

        mediaRecorder.stop();

        startBtn.disabled = false;
        stopBtn.disabled = true;

        statusText.innerText = "Status: Processing audio...";

    }
}


async function sendAudio(audioFile) {

    const formData = new FormData();

    formData.append("file", audioFile);

    try {

        const response = await fetch(
            "/api/speech/transcribe",
            {
                method: "POST",
                body: formData
            }
        );

        if (!response.ok) {
            throw new Error("Transcription failed. Status: " + response.status);
        }

        const result = await response.json();

        document.getElementById("language").innerText =
            result.language;

        document.getElementById("transcription").value =
            result.transcribedText;

        statusText.innerText = "Status: Transcription completed!";

        loadHistory();

    } catch (error) {

        statusText.innerText = "Status: Error occurred";

        alert(error.message);

    }
}


async function loadHistory() {

    try {

        const response = await fetch("/api/transcriptions");

        if (!response.ok) {
            throw new Error("Unable to load history");
        }

        const records = await response.json();

        const historyDiv = document.getElementById("history");

        historyDiv.innerHTML = "";

        records.forEach(record => {

            const item = document.createElement("div");

            item.className = "history-item";

            const language = document.createElement("p");
            language.textContent = "Language: " + record.language;

            const text = document.createElement("p");
            text.textContent = record.transcribedText;

            item.appendChild(language);
            item.appendChild(text);

            historyDiv.appendChild(item);

        });

    } catch (error) {

        console.error(error);

    }
}