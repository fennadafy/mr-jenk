#!/bin/bash

set -e

echo "Installing frontend dependencies..."

cd "$(dirname "$0")/../frontend"

rm -rf .angular/cache

npm install

echo "Frontend setup completed!" echo "Run 'make start-front' to start Angular"


