#!/bin/bash

# Input parameters
VIDEO_PATH="$1"
OUTPUT_DIR="$2"
INTERVAL_SECONDS=5          # Thumbnail every 5 seconds
THUMB_WIDTH=160             # Thumbnail width in pixels
ROWS=5                      # Rows per sprite image
COLS=5                      # Columns per sprite image
TMP_DIR="$OUTPUT_DIR/tmp"

mkdir -p "$TMP_DIR"

# 1. Extract thumbnails every INTERVAL_SECONDS
ffmpeg -i "$VIDEO_PATH" -vf "fps=1/${INTERVAL_SECONDS},scale=${THUMB_WIDTH}:-1" "$TMP_DIR/thumb%05d.jpg"


# 2. Build sprites
# Count total thumbnails
TOTAL_IMAGES=$(ls "$TMP_DIR"/*.jpg | wc -l)
IMAGES_PER_SPRITE=$((ROWS * COLS))
SPRITE_COUNT=$(( (TOTAL_IMAGES + IMAGES_PER_SPRITE - 1) / IMAGES_PER_SPRITE ))

echo "Total images: $TOTAL_IMAGES"
echo "Images per sprite: $IMAGES_PER_SPRITE"
echo "Sprite count: $SPRITE_COUNT"

# 3. Generate sprite images
for ((i=0; i<SPRITE_COUNT; i++)); do
    START_INDEX=$((i * IMAGES_PER_SPRITE + 1))
    END_INDEX=$((START_INDEX + IMAGES_PER_SPRITE - 1))

    # List images to include
    IMAGE_LIST=$(ls "$TMP_DIR"/thumb*.jpg | sed -n "${START_INDEX},${END_INDEX}p")

    # Build montage using ImageMagick
    montage $IMAGE_LIST -tile ${COLS}x${ROWS} -geometry +0+0 "$OUTPUT_DIR/sprite${i}.jpg"
done

# 4. Generate VTT file
THUMB_HEIGHT=$(identify "$TMP_DIR/thumb00001.jpg" | awk '{print $3}' | cut -dx -f2)
THUMB_WIDTH_ACTUAL=$(identify "$TMP_DIR/thumb00001.jpg" | awk '{print $3}' | cut -dx -f1)

echo "WEBVTT" > "$OUTPUT_DIR/thumbnails.vtt"

COUNTER=0
for ((i=0; i<SPRITE_COUNT; i++)); do
    for ((r=0; r<ROWS; r++)); do
        for ((c=0; c<COLS; c++)); do
            START=$((COUNTER * INTERVAL_SECONDS))
            END=$(((COUNTER + 1) * INTERVAL_SECONDS))
            X=$((c * THUMB_WIDTH_ACTUAL))
            Y=$((r * THUMB_HEIGHT))
            echo "" >> "$OUTPUT_DIR/thumbnails.vtt"
            printf "%02d:%02d.%03d --> %02d:%02d.%03d\n" $((START/60)) $((START%60)) 0 $((END/60)) $((END%60)) 0 >> "$OUTPUT_DIR/thumbnails.vtt"
            echo "sprite${i}.jpg#xywh=${X},${Y},${THUMB_WIDTH_ACTUAL},${THUMB_HEIGHT}" >> "$OUTPUT_DIR/thumbnails.vtt"
            COUNTER=$((COUNTER + 1))
            if [ $COUNTER -ge $TOTAL_IMAGES ]; then
                break 3
            fi
        done
    done
done

# 5. Cleanup
rm -r "$TMP_DIR"
