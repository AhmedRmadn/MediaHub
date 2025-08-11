#!/bin/bash

# Usage: ./generate_poster.sh input_video output_image
# Example: ./generate_poster.sh my_video.mp4 poster.jpg

INPUT="$1"
OUTPUT="$2"

if [ -z "$INPUT" ] || [ -z "$OUTPUT" ]; then
  echo "Usage: $0 <input_video> <output_image>"
  exit 1
fi

# Extract a frame at 10 seconds (change -ss if needed)
# Resize to 360px height, keeping aspect ratio
ffmpeg -y -ss 10 -i "$INPUT" -vframes 1 \
  -vf "scale=-1:360" \
  -q:v 2 "$OUTPUT"
