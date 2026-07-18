# Igris — Personal AI Voice Assistant

Igris is a full-stack AI assistant that listens, understands, and responds — built from scratch with speech recognition, local AI reasoning, and natural voice replies.

## Features

- 🎙️ Speech-to-text using Whisper (understands Hindi, English, and Hinglish)
- 🧠 Smart AI reasoning powered by Ollama (local LLM)
- ⚡ Instant actions — opens apps, searches the web, plays music
- 🔊 Natural voice replies using edge-tts
- 🌐 Full web dashboard with login, signup, profile, and chat interface
- 🎤 Browser-based mic support for the web dashboard

## Tech Stack

- **Backend**: Java, Spring Boot
- **Speech Processing**: Whisper (Python), edge-tts
- **AI Brain**: Ollama (local LLM)
- **Frontend**: HTML, CSS, JavaScript

## How it works

1. User speaks or types a command
2. Whisper converts speech to text
3. The command is matched against known actions, or passed to the AI brain for open-ended questions
4. Igris performs the action and replies — both in text and voice

## Screenshots

*(Add your screenshots here)*

## Setup

1. Install Python dependencies: `pip install openai-whisper flask edge-tts pydub`
2. Install Ollama and pull a model: `ollama pull llama3.2:1b`
3. Run the Whisper server: `python whisper_server.py`
4. Run the Java app: `mvn spring-boot:run`
5. Open `http://localhost:8080` in your browser
