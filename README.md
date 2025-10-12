# My First Strands Agent

A Strands AI agent powered by OpenAI that can perform calculations, tell time, and count letters in words.

## Features

- **OpenAI Integration**: Uses GPT-4o model via Strands Agents SDK
- **Custom Tools**:
  - Calculator for mathematical operations
  - Current time retrieval
  - Letter counter for word analysis
- **Interactive CLI**: Clean command-line interface with user input
- **Clean Output**: Displays only final agent responses without verbose logging

## Installation

1. Install dependencies:
```bash
pip install 'strands-agents[openai]' strands-agents-tools
```

2. Set up your OpenAI API key:
```bash
cp .env.example .env
# Edit .env and add your OpenAI API key
```

## Configuration

The agent is configured in `agent.py` with:
- Model: `gpt-4o` (customizable to gpt-4o-mini, gpt-4-turbo, or gpt-3.5-turbo)
- Max tokens: 1000
- Temperature: 0.7

## Usage

Run the agent:
```bash
python agent.py
```

Example interaction:
```
Strands Agent with OpenAI
==================================================
Type your question or 'exit' to quit

You: What is the time right now?

Agent:
The current time is 11:30 AM.

You: Calculate 3111696 / 74088

Agent:
The result is 42.

You: How many letter R's are in the word "strawberry"?

Agent:
There are 3 letter R's in the word "strawberry".

You: exit
Goodbye!
```

## Project Structure

- `agent.py` - Main agent implementation with OpenAI configuration
- `__init__.py` - Package initialization
- `.env.example` - Example environment configuration

## License

MIT
