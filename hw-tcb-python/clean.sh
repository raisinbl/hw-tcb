#!/bin/bash

# Clean Python cache files and directories

echo "Cleaning Python cache files..."

# Remove __pycache__ directories
find . -type d -name "__pycache__" -exec rm -rf {} + 2>/dev/null

# Remove .pyc files
find . -type f -name "*.pyc" -delete

# Remove .pyo files
find . -type f -name "*.pyo" -delete

# Remove .pyd files
find . -type f -name "*.pyd" -delete

# Remove .pytest_cache
find . -type d -name ".pytest_cache" -exec rm -rf {} + 2>/dev/null

# Remove .coverage files
find . -type f -name ".coverage" -delete

# Remove htmlcov directory
find . -type d -name "htmlcov" -exec rm -rf {} + 2>/dev/null

# Remove *.egg-info directories
find . -type d -name "*.egg-info" -exec rm -rf {} + 2>/dev/null

echo "✓ Cleanup complete!"
