#!/bin/bash

#put commands here to compile and run your app from command line
# Compile and run the app from the project root
cd "$(dirname "$0")"
javac -d bin src/main/*.java && java -cp bin main.MainMenu