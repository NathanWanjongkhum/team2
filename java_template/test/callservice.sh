#!/bin/bash

# --- CONFIGURATION BLOCK ---
NUM_RUNS=5              # Run 1 is cold start
REGION="us-east-2"
TARGET_HANDLER="process_image_resize"
NEW_WIDTH=1024
NEW_HEIGHT=1024

# Arrays of components to test
PROCESSORS=(
    "ChatGPT_S3ImageProcessor" 
    "Gemini_S3ImageProcessor" 
    "Claude_S3ImageProcessor"
)
IMAGES=("10kb_image.jpg" "100kb_image.jpg" "5mb_image.jpg" )

# Bucket Names
INPUT_BUCKET="team2-test-images"
OUTPUT_BUCKET="team2-test-output-images"

# CSV Output File
OUTPUT_CSV="lambda_performance_metrics_$(date +%Y%m%d_%H%M%S).csv"

# --- LOGGING SETUP ---
# Header for the CSV file. Metrics (Throughput/Cost/Avg/Min/Max) are calculated from this data later.
echo "Processor,Image_Size,Run_Number,Latency_Seconds,Handler,Input_Filename,Output_Filename,AWS_Response_Metadata" > $OUTPUT_CSV

echo "Starting performance test: ${#PROCESSORS[@]} processors x ${#IMAGES[@]} images x ${NUM_RUNS} runs = $((${#PROCESSORS[@]} * ${#IMAGES[@]} * ${NUM_RUNS})) total tests."

# --- TEST LOOP ---
for PROCESSOR in "${PROCESSORS[@]}"; do
    SHORT_NAME=$(echo $PROCESSOR | cut -d'_' -f1)
    
    for IMAGE in "${IMAGES[@]}"; do
        IMAGE_BASE=$(basename $IMAGE .jpg)

        echo "--- Testing $PROCESSOR with $IMAGE ---"
        
        for i in $(seq 1 $NUM_RUNS); do
            
            OUTPUT_IMAGE="${IMAGE_BASE}_${SHORT_NAME}_run_${i}_${NEW_WIDTH}x${NEW_HEIGHT}.png"

            JSON_PAYLOAD=$(cat <<EOF
{
  "handler": "${TARGET_HANDLER}",
  "inputBucket": "${INPUT_BUCKET}",
  "outputBucket": "${OUTPUT_BUCKET}",
  "inputImage": "${IMAGE}",
  "outputImage": "${OUTPUT_IMAGE}", 
  "newWidth": ${NEW_WIDTH}, 
  "newHeight": ${NEW_HEIGHT}
}
EOF
)
            TEMP_OUT=$(mktemp)
            
            # --- EXECUTION AND LATENCY MEASUREMENT ---
            START_TIME=$(date +%s.%N)
            
            AWS_RESPONSE_METADATA=$(
                aws lambda invoke \
                    --invocation-type RequestResponse \
                    --cli-binary-format raw-in-base64-out \
                    --function-name $PROCESSOR \
                    --region $REGION \
                    --payload "$JSON_PAYLOAD" \
                    $TEMP_OUT 2>&1
            )
            
            END_TIME=$(date +%s.%N)
            
            LATENCY=$(echo "$END_TIME - $START_TIME" | bc)
            
            rm $TEMP_OUT

            echo "${PROCESSOR},${IMAGE},${i},${LATENCY},${TARGET_HANDLER},${IMAGE},${OUTPUT_IMAGE},\"${AWS_RESPONSE_METADATA}\"" >> $OUTPUT_CSV
            
            echo "  Run $i complete. Latency: ${LATENCY}s. Output: $OUTPUT_IMAGE"
        done
        echo "--- Finished $IMAGE ---"
    done
done

echo "--- Test Complete ---"

