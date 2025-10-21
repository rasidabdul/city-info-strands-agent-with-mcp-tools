# Weather & City Population Strands Agent with Custom MCP Tools

A **Strands AI Agent** that demonstrates how to build an intelligent assistant using OpenAI models with custom MCP (Model Context Protocol) tools. This project combines weather forecasting, weather alerts, and worldwide city population information into a single conversational agent.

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

### Key Components

**1. Main Agent** (`city_population_weather_strand_agent.py`)
- Uses OpenAI's GPT-4o model via Strands SDK
- Interactive CLI interface for conversational queries
- Connects to multiple MCP tool servers simultaneously
- Suppresses verbose logging for clean user experience

**2. Custom MCP Tools** (in `tools/` directory)

**Weather Tool** (`tools/tool_weather.py`):
- `get_forecast()` - Fetches weather forecasts using latitude/longitude coordinates
- `get_alerts()` - Retrieves active weather alerts by US state code
- Data source: US National Weather Service API (free, no API key required)

**City Population Tool** (`tools/tool_city_population.py`):
- `get_city_population()` - Gets population for any city worldwide with optional country filtering
- `compare_city_populations()` - Compares populations between two cities
- Data source: OpenDataSoft GeoNames API (free, no API key required)

### Design Patterns

This project demonstrates:
- **MCP Pattern**: Each tool runs as an independent FastMCP server subprocess
- **Agent Integration**: Main agent creates MCP clients that connect via stdio communication
- **Tool Discovery**: Tools are automatically discovered and made available to the AI model
- **Async Execution**: All external API calls use async/await for optimal performance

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

### Execution Flow

1. **User Query**: User asks a question (e.g., "What's Tokyo's population?")
2. **AI Processing**: GPT-4o analyzes the query and decides which tool(s) to call
3. **Tool Execution**: MCP clients execute the appropriate tool functions via stdio communication
4. **Data Retrieval**: Tools make async API calls to external data sources
5. **Response Formatting**: Results are returned and formatted into a natural language response
6. **Clean Display**: Custom handler suppresses verbose logging and shows only the final answer

### Technical Flow

1. **MCP Server Tools**: Each tool is a FastMCP server that runs as a subprocess
2. **MCP Clients**: The main agent creates MCP clients to connect to each tool server via stdio
3. **Tool Discovery**: Tools are automatically discovered and made available to the agent
4. **Agent Execution**: The OpenAI model decides which tools to call based on user queries
5. **Async Processing**: All external API calls use async/await for optimal performance

## API Requirements

- **OpenAI API Key**: Required for the agent model (set in `.env`)
- **Weather Data**: Uses the free US National Weather Service API (no key required)
- **Population Data**: Uses the free OpenDataSoft public API (no key required)

## Tech Stack

- **Python**: Core programming language
- **Strands Agents SDK**: Framework for building AI agents
- **OpenAI API**: GPT-4o model for natural language processing
- **FastMCP**: Library for creating MCP server tools
- **httpx**: Async HTTP client for external API calls
- **MCP (Model Context Protocol)**: Standard for tool integration with AI agents

## Use Cases

This project is ideal for:
- Learning how to build modular AI agents with reusable tool components
- Understanding MCP (Model Context Protocol) implementation
- Creating conversational interfaces for data retrieval
- Combining multiple data sources into a single AI assistant
- Building production-ready AI tools with clean separation of concerns

## License

MIT
