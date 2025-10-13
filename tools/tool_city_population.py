from typing import Any
import httpx
from mcp.server.fastmcp import FastMCP

# Initialize FastMCP server
mcp = FastMCP("city_population")

# Constants - Using OpenDataSoft Explore API v2.1
OPENDATASOFT_BASE_URL = "https://public.opendatasoft.com/api/explore/v2.1/catalog/datasets/geonames-all-cities-with-a-population-1000/records"

async def make_api_request(url: str, params: dict) -> dict[str, Any] | None:
    """Make a request to the OpenDataSoft API v2.1 with proper error handling."""
    async with httpx.AsyncClient() as client:
        try:
            response = await client.get(url, params=params, timeout=30.0)
            response.raise_for_status()
            return response.json()
        except Exception as e:
            print(f"API request error: {str(e)}")
            return None

@mcp.tool()
async def get_city_population(city: str, country: str = "") -> str:
    """Get the current population of a city worldwide using OpenDataSoft GeoNames API.

    Args:
        city: Name of the city (e.g., "New York", "Los Angeles", "London", "Tokyo")
        country: Optional country name to narrow down search (e.g., "United States", "United Kingdom", "Japan")
    """
    # Build the query using API v2.1 format
    query = city
    where_clause = f'name like "{city}"'

    if country:
        where_clause += f' and cou_name_en like "{country}"'
        query = f"{city}, {country}"

    params = {
        "where": where_clause,
        "select": "name, population, cou_name_en, coordinates, timezone",
        "limit": 10,
        "order_by": "population DESC"
    }

    data = await make_api_request(OPENDATASOFT_BASE_URL, params)

    if not data:
        return f"Unable to fetch population data for {query}."

    records = data.get("results", [])

    if not records:
        return f"No population data found for {query}. Please check the city name."

    # Parse the response - show top 3 results
    results = []
    for record in records[:3]:
        city_name = record.get("name", "Unknown")
        country_name = record.get("cou_name_en", "Unknown")
        population = record.get("population", 0)

        # Format population with commas
        if isinstance(population, (int, float)) and population > 0:
            population_str = f"{int(population):,}"
        else:
            population_str = "Not available"

        # Get additional info if available
        timezone = record.get("timezone", "")
        extra_info = ""
        if timezone:
            extra_info = f"\nTimezone: {timezone}"

        result = f"""
City: {city_name}, {country_name}
Population: {population_str}{extra_info}
"""
        results.append(result)

    if len(records) > 1:
        header = f"Found {len(records)} cities matching '{city}'. Showing top {min(3, len(records))} by population:\n"
        return header + "\n---\n".join(results)
    else:
        return results[0]

@mcp.tool()
async def compare_city_populations(city1: str, city2: str, country1: str = "", country2: str = "") -> str:
    """Compare the populations of two cities worldwide.

    Args:
        city1: Name of the first city
        city2: Name of the second city
        country1: Optional country name for first city (e.g., "United States", "United Kingdom")
        country2: Optional country name for second city (e.g., "France", "Japan")
    """
    # Get population for both cities
    pop1_result = await get_city_population(city1, country1)
    pop2_result = await get_city_population(city2, country2)

    return f"""
Population Comparison:

{city1}:
{pop1_result}

{city2}:
{pop2_result}
"""

if __name__ == "__main__":
    # Initialize and run the server
    mcp.run(transport='stdio')
