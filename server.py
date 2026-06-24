import os
import subprocess
from mcp.server.fastmcp import FastMCP

# Initialize the server
mcp = FastMCP("se333-mcp-server")

@mcp.tool()
def run_tests() -> str:
    """Executes the maven test suite and returns the output."""
    try:
        # Runs mvn test in the shell
        result = subprocess.run(["mvn", "test"], capture_output=True, text=True)
        return f"STDOUT: {result.stdout}\nSTDERR: {result.stderr}"
    except Exception as e:
        return f"Error running tests: {str(e)}"

@mcp.tool()
def parse_jacoco() -> str:
    """Locates and parses the JaCoCo XML report."""
    jacoco_path = "target/site/jacoco/jacoco.xml"
    if not os.path.exists(jacoco_path):
        return "Error: jacoco.xml not found. Please run tests first."
    
    # Simple return of file contents for the AI to analyze
    with open(jacoco_path, 'r') as f:
        return f.read()

@mcp.tool()
def write_test_file(path: str, content: str) -> str:
    """Writes a new test file to the project directory."""
    try:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, 'w') as f:
            f.write(content)
        return f"Successfully wrote test to {path}"
    except Exception as e:
        return f"Failed to write file: {str(e)}"

if __name__ == "__main__":
    mcp.run()