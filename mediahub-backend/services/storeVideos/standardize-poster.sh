#!/bin/bash

INPUT_FILE="$1"
OUTPUT_FILE="$2"
WIDTH="$3"
HEIGHT="$4"

if [ -z "$INPUT_FILE" ] || [ -z "$OUTPUT_FILE" ] || [ -z "$WIDTH" ] || [ -z "$HEIGHT" ]; then
    echo "Usage: $0 <input_image> <output_image> <width> <height>"
    exit 1
fi

ffmpeg -hide_banner -loglevel error -y -i "$INPUT_FILE" \
  -vf "scale=w=$WIDTH:h=$HEIGHT:force_original_aspect_ratio=decrease,pad=$WIDTH:$HEIGHT:-1:-1:color=black,format=yuv420p" \
  -frames:v 1 -q:v 2 "$OUTPUT_FILE"
