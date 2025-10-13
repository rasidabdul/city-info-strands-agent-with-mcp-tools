# Weather & City Population Strands Agent with Custom MCP Tools

A Strands AI agent powered by OpenAI that combines custom MCP (Model Context Protocol) tools to provide weather forecasts, weather alerts, and worldwide city population information.

## Features

- **OpenAI Integration**: Uses GPT-4o model via Strands Agents SDK
- **Custom MCP Tools**:
  - **Weather Tool**: Fetches weather forecasts and active alerts using the US National Weather Service API
    - Get detailed weather forecasts by coordinates (latitude/longitude)
    - Check active weather alerts by US state code
  - **City Population Tool**: Retrieves population data for cities worldwide using OpenDataSoft GeoNames API
    - Get population for any city globally
    - Compare populations between cities
    - Search with optional country filtering
- **Interactive CLI**: Clean command-line interface with conversational input
- **Clean Output**: Displays only final agent responses without verbose logging
- **MCP Architecture**: Demonstrates how to create and integrate custom MCP server tools with Strands Agents

## Architecture

This project demonstrates:
- Creating custom MCP server tools using FastMCP
- Connecting multiple MCP clients to a single Strands Agent
- Tool discovery and automatic integration
- Async tool execution with external API calls

## Installation

1. Install dependencies:
```bash
pip install 'strands-agents[openai]' mcp httpx
```

2. Set up your OpenAI API key:
```bash
cp .env.example .env
# Edit .env and add your OpenAI API key
```

## Configuration

The agent is configured in `city_population_weather_strand_agent.py` with:
- **Model**: `gpt-4o` (customizable to gpt-4o-mini, gpt-4-turbo, or gpt-3.5-turbo)
- **Max tokens**: 1500
- **Temperature**: 0.7

## Usage

Run the agent:
```bash
python city_population_weather_strand_agent.py
```

Example interaction:
```
Weather & City Population Strands Agent with OpenAI + MCP
============================================================
Ask about weather forecasts, alerts, and city populations!

Examples:
  Weather:
    - What's the weather forecast for NYC? (latitude: 40.7128, longitude: -74.0060)
    - Are there any weather alerts in California?
    - Get me the forecast for latitude 34.0522, longitude -118.2437

  City Population (Worldwide):
    - What is the population of New York?
    - How many people live in Tokyo, Japan?
    - Compare the populations of London and Paris

Type your question or 'exit' to quit

Connected to MCP servers:
  - Weather tools: 2 tools
  - City population tools: 2 tools
  - Total: 4 tools available

You: What's the population of Tokyo?

Agent:
Tokyo, Japan has a population of approximately 13,960,000 people.

You: What's the weather forecast for San Francisco?

Agent:
Here's the weather forecast for San Francisco (latitude: 37.7749, longitude: -122.4194):

Tonight:
Temperature: 58°F
Wind: 10 mph W
Forecast: Partly cloudy with a low around 58. West wind around 10 mph.

You: exit
Goodbye!
```

## Project Structure

```
weather-strands-agent-with-custom-mcp-tool/
├── city_population_weather_strand_agent.py  # Main agent implementation
├── tools/
│   ├── __init__.py
│   ├── tool_weather.py                      # Weather MCP server tool
│   └── tool_city_population.py              # City population MCP server tool
├── __init__.py
├── .env.example                             # Example environment configuration
├── .gitignore
└── README.md
```

## MCP Tools

### Weather Tool (`tools/tool_weather.py`)
- `get_forecast(latitude, longitude)`: Get weather forecast for coordinates
- `get_alerts(state)`: Get active weather alerts for a US state (2-letter code)
- Data source: US National Weather Service API

### City Population Tool (`tools/tool_city_population.py`)
- `get_city_population(city, country?)`: Get population for a city worldwide
- `compare_city_populations(city1, city2, country1?, country2?)`: Compare populations
- Data source: OpenDataSoft GeoNames API with 1000+ population cities

## How It Works

1. **MCP Server Tools**: Each tool is a FastMCP server that runs as a subprocess
2. **MCP Clients**: The main agent creates MCP clients to connect to each tool server via stdio
3. **Tool Discovery**: Tools are automatically discovered and made available to the agent
4. **Agent Execution**: The OpenAI model decides which tools to call based on user queries
5. **Clean Output**: A custom response handler ensures only final answers are displayed

## API Requirements

- **OpenAI API Key**: Required for the agent model (set in `.env`)
- **Weather Data**: Uses the free US National Weather Service API (no key required)
- **Population Data**: Uses the free OpenDataSoft public API (no key required)

## License

MIT
