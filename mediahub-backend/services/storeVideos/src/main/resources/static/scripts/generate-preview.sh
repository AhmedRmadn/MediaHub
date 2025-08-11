#!/bin/bash

# This script generates a highly optimized 6-second video preview for web use.
# It creates a small, muted, 240p video file ideal for homepage hover previews.

# Exit immediately if a command fails
set -e

# --- Configuration ---
CLIP_DURATION=2 # Duration of each clip in seconds. 3 clips * 2s = 6s total preview.
RESOLUTION_H=240 # Target height in pixels (240p).
CRF_VALUE=28     # Compression level (higher value = smaller file). 28 is aggressive.

# --- Input Validation ---
if [ $# -eq 0 ]; then
    echo "❌ Error: No input file provided."
    echo "Usage: $0 <input_video_file>"
    exit 1
fi

INPUT_FILE="$1"
OUTPUT_FILE="$2"

if [ ! -f "$INPUT_FILE" ]; then
    echo "❌ Error: File not found at '$INPUT_FILE'"
    exit 1
fi

echo "🎬 Input video: $INPUT_FILE"
echo "ട്ടു Output preview: $OUTPUT_FILE"

# --- Get Video Duration ---
DURATION=$(ffprobe -v error -show_entries format=duration -of default=noprint_wrappers=1:nokey=1 "$INPUT_FILE")

if [ -z "$DURATION" ]; then
    echo "❌ Error: Could not determine video duration."
    exit 1
fi

echo "⏱️ Video duration: ${DURATION}s"

# --- Calculate Clip Start Times ---
# Using 'awk' for floating-point math for better portability.
START_CLIP_START=0
MID_CLIP_START=$(awk -v d="$DURATION" -v c="$CLIP_DURATION" 'BEGIN {print d / 2 - c / 2}')
END_CLIP_START=$(awk -v d="$DURATION" -v c="$CLIP_DURATION" 'BEGIN {print d - c}')

# For very short videos, start times could be negative. This ensures they start at 0.
if [ "$(awk -v v="$MID_CLIP_START" 'BEGIN{print(v<0)}')" -eq 1 ]; then
    MID_CLIP_START=0
fi
if [ "$(awk -v v="$END_CLIP_START" 'BEGIN{print(v<0)}')" -eq 1 ]; then
    END_CLIP_START=0
fi

echo "✂️ Clipping from start: ${START_CLIP_START}s, middle: ${MID_CLIP_START}s, end: ${END_CLIP_START}s"

# --- Construct FFmpeg Filter (Video Only) ---
# This filter processes video only, ignoring the audio.
FILTER_COMPLEX=" \
[0:v]trim=start=${START_CLIP_START}:duration=${CLIP_DURATION},setpts=PTS-STARTPTS[v1]; \
[0:v]trim=start=${MID_CLIP_START}:duration=${CLIP_DURATION},setpts=PTS-STARTPTS[v2]; \
[0:v]trim=start=${END_CLIP_START}:duration=${CLIP_DURATION},setpts=PTS-STARTPTS[v3]; \
[v1][v2][v3]concat=n=3:v=1:a=0[vconcat]; \
[vconcat]scale=-2:${RESOLUTION_H}[outv] \
"

# --- Execute FFmpeg Command ---
echo "⏳ Generating optimized web preview (240p, muted)..."
ffmpeg -y -i "$INPUT_FILE" \
-filter_complex "$FILTER_COMPLEX" \
-map "[outv]" \
-an \
-c:v libx264 -preset fast -crf ${CRF_VALUE} \
-movflags +faststart \
"$OUTPUT_FILE"

echo "✅ Success! Optimized preview saved to '$OUTPUT_FILE'"