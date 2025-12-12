#!/bin/bash

# JSON object to pass to Lambda Function
# json={"\"row\"":50,"\"col\"":10,"\"bucketname\"":\"test.bucket.462562.f25.nw\"","\"filename\"":\"test.csv\""}

inputBucket="team2-test-images"
outputBucket="team2-test-output-images"
inputImages=("10kb_image.jpg" "100kb_image.jpg" "5mb_image.jpg")
outputImages=("10kb_image_Claude_" "100kb_image_Claude_" "5mb_image_Claude_")

PROCESSORS=( "Claude_S3ImageProcessor_Resize" "Claude_S3ImageProcessor_Grayscale" "Claude_S3ImageProcessor_EdgeEnhancement" "Claude_S3ImageProcessor_ContrastEnhancement" )
PROCESSOR_NAMES=( "Resize" "Grayscale" "EdgeEnhancement" "ContrastEnhancement" )
REGION="us-east-2"

RUNS=1

# Create CSV file with headers
CSV_FILE="benchmark_results.csv"
echo "run,image,processor,duration_seconds" > $CSV_FILE

# Warm up Lambda functions
echo "Warming up Lambda functions..."
for processor in "${PROCESSORS[@]}"; do
  json_payload='{"inputBucket":"'"$inputBucket"'","outputBucket":"'"$outputBucket"'","inputImage":"'"${inputImages[0]}"'","outputImage":"warmup.png","newWidth":1024,"newHeight":1024,"scale":1.5,"offset":2.0}'
  aws lambda invoke \
    --invocation-type RequestResponse \
    --cli-binary-format raw-in-base64-out \
    --function-name $processor \
    --region $REGION \
    --payload "$json_payload" \
    /dev/stdout 2>/dev/null | head -n 1 | head -c -2 ; echo
done
echo "Warm-up complete."
echo ""

# Loop through runs and images
for ((run=1; run<=RUNS; run++)); do
  for ((img_idx=0; img_idx<${#inputImages[@]}; img_idx++)); do
    for ((proc_idx=0; proc_idx<${#PROCESSORS[@]}; proc_idx++)); do
      processor=${PROCESSORS[$proc_idx]}
      processor_name=${PROCESSOR_NAMES[$proc_idx]}
      image=${inputImages[$img_idx]}
      
      # Update JSON with current image
      json_payload='{"inputBucket":"'"$inputBucket"'","outputBucket":"'"$outputBucket"'","inputImage":"'"$image"'","outputImage":"'"${outputImages[$img_idx]}"'_'"${processor_name,,}"'_run'"$run"'.png","newWidth":1024,"newHeight":1024,"scale":1.5,"offset":2.0}'
      
      # Measure execution time
      start=$(date +%s%N)
      output=$(aws lambda invoke \
                      --invocation-type RequestResponse \
                      --cli-binary-format raw-in-base64-out \
                      --function-name $processor \
                      --region $REGION \
                      --payload "$json_payload" \
                      /dev/stdout 2>/dev/null | head -n 1 | head -c -2 ; echo)
      end=$(date +%s%N)
      
      duration=$(echo "scale=3; ($end - $start) / 1000000000" | bc)
      
      echo "Output: $output"
      echo "$run,$image,$processor_name,$duration" >> $CSV_FILE
      echo "Run $run: $image - $processor_name: ${duration}s"
    done
  done
done

echo ""
echo "Results saved to $CSV_FILE"