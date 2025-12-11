#!/bin/bash
python3 faas_runner.py -f functions/resizeTest.json -e experiments/resizeTest.json
python3 faas_runner.py -f functions/grayscaleTest.json -e experiments/grayscaleTest.json
python3 faas_runner.py -f functions/edgeEnhancementTest.json -e experiments/edgeEnhancementTest.json
python3 faas_runner.py -f functions/contrastEnhancementTest.json -e experiments/contrastEnhancementTest.json
