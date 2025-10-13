from strands import Agent
from strands.models.openai import OpenAIModel
from strands.tools.mcp.mcp_client import MCPClient
from mcp.client.stdio import stdio_client, StdioServerParameters
import os
import sys
from io import StringIO
from contextlib import contextmanager

# Configure MCP client to connect to the weather tool server
weather_mcp_client = MCPClient(
    lambda: stdio_client(
        StdioServerParameters(
            command="python",
            args=["tools/tool_weather.py"]
        )
    )
)

# Configure MCP client to connect to the city population tool server
city_population_mcp_client = MCPClient(
    lambda: stdio_client(
        StdioServerParameters(
            command="python",
            args=["tools/tool_city_population.py"]
        )
    )
)

# Configure OpenAI model
model = OpenAIModel(
    client_args={
        "api_key": os.getenv("OPENAI_API_KEY"),  # Set your API key in environment
    },
    model_id="gpt-4o",  # Options: gpt-4o, gpt-4o-mini, gpt-4-turbo, gpt-3.5-turbo
    params={
        "max_tokens": 1500,
        "temperature": 0.7,
    }
)

@contextmanager
def suppress_stdout():
    """Context manager to suppress stdout output."""
    old_stdout = sys.stdout
    sys.stdout = StringIO()
    try:
        yield
    finally:
        sys.stdout = old_stdout

def print_response(response):
    """Parse and print the agent response in a clean, readable format."""
    if hasattr(response, 'content'):
        # Handle structured response object
        for content in response.content:
            if hasattr(content, 'text'):
                print(content.text)
            elif isinstance(content, dict) and 'text' in content:
                print(content['text'])
            else:
                print(content)
    elif isinstance(response, str):
        # Handle string response
        print(response)
    elif isinstance(response, list):
        # Handle list of responses
        for item in response:
            if hasattr(item, 'text'):
                print(item.text)
            elif isinstance(item, dict) and 'text' in item:
                print(item['text'])
            else:
                print(item)
    else:
        # Fallback - print as is
        print(response)


# Interactive mode - get prompt from user
if __name__ == "__main__":
    print("Weather & City Population Strands Agent with OpenAI + MCP")
    print("=" * 60)
    print("Ask about weather forecasts, alerts, and city populations!")
    print("\nExamples:")
    print("  Weather:")
    print("    - What's the weather forecast for NYC? (latitude: 40.7128, longitude: -74.0060)")
    print("    - Are there any weather alerts in California?")
    print("    - Get me the forecast for latitude 34.0522, longitude -118.2437")
    print("\n  City Population (Worldwide):")
    print("    - What is the population of New York?")
    print("    - How many people live in Tokyo, Japan?")
    print("    - Compare the populations of London and Paris")
    print("\nType your question or 'exit' to quit\n")

    # Connect to both MCP servers and create agent with all MCP tools
    with weather_mcp_client, city_population_mcp_client:
        # Automatically discover and list tools from both MCP servers
        weather_tools = weather_mcp_client.list_tools_sync()
        city_tools = city_population_mcp_client.list_tools_sync()

        # Combine tools from both servers
        all_tools = weather_tools + city_tools

        # Create agent with OpenAI model and all MCP tools
        agent = Agent(model=model, tools=all_tools, callback_handler=None)

        print(f"Connected to MCP servers:")
        print(f"  - Weather tools: {len(weather_tools)} tools")
        print(f"  - City population tools: {len(city_tools)} tools")
        print(f"  - Total: {len(all_tools)} tools available\n")

        while True:
            user_input = input("You: ").strip()

            if user_input.lower() in ['exit', 'quit', 'q']:
                print("Goodbye!")
                break

            if not user_input:
                continue

            try:
                # Get response from agent (suppress intermediate output)
                with suppress_stdout():
                    response = agent(user_input)

                # Parse and print only the final response
                print("\nAgent: ")
                print_response(response)
                print()

            except Exception as e:
                print(f"\nError: {str(e)}\n")
