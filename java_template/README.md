# Team 2 Project

## Lambda function settings

`Runtime`: Java 25
`Architecture`: x86_64

Everything else is set to defualt.

S3ImageProcessor: Gemini
ImageProcessor: ChatGPT
s3_image_processing: Claude

## S3 Bucket settings

`AWS Region`: US East (Ohio) us-east-2
`Bucket Name`: team2-test-images

Everything else is set to defualt.

## Manual Edits

1) Added `package lambda;` to all java files

2) Added the awssdk by Claude output

```xml
<dependencies>
    <dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>s3</artifactId>
    <version>2.20.0</version>
</dependency>
```
