const express = require('express');
const AWS = require('aws-sdk');
const cors = require('cors');
const path = require('path');

const app = express();
const PORT = 3000;

// Configure AWS
AWS.config.update({
  region: process.env.AWS_REGION || 'us-east-1'
});

const s3 = new AWS.S3();
const BUCKET_NAME = process.env.S3_BUCKET || 'your-bucket-name';

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.static('public'));

// Routes

// 1. Initiate Multipart Upload
app.post('/api/initiate-multipart', async (req, res) => {
  try {
    const { fileName, fileType } = req.body;

    const params = {
      Bucket: BUCKET_NAME,
      Key: `uploads/${Date.now()}-${fileName}`,
      ContentType: fileType
    };

    const result = await s3.createMultipartUpload(params).promise();

    res.json({
      uploadId: result.UploadId,
      key: result.Key
    });
  } catch (error) {
    console.error('Error initiating multipart upload:', error);
    res.status(500).json({ error: error.message });
  }
});

// 2. Generate Presigned URL for Part
app.post('/api/presigned-part', async (req, res) => {
  try {
    const { uploadId, partNumber, key } = req.body;

    const params = {
      Bucket: BUCKET_NAME,
      Key: key,
      PartNumber: partNumber,
      UploadId: uploadId,
      Expires: 3600 // 1 hour
    };

    const presignedUrl = await s3.getSignedUrlPromise('uploadPart', params);

    res.json({ presignedUrl });
  } catch (error) {
    console.error('Error generating presigned URL:', error);
    res.status(500).json({ error: error.message });
  }
});

// 3. Complete Multipart Upload
app.post('/api/complete-multipart', async (req, res) => {
  try {
    const { uploadId, key, parts } = req.body;

    const params = {
      Bucket: BUCKET_NAME,
      Key: key,
      UploadId: uploadId,
      MultipartUpload: {
        Parts: parts
      }
    };

    const result = await s3.completeMultipartUpload(params).promise();

    res.json({
      success: true,
      location: result.Location,
      bucket: result.Bucket,
      key: result.Key
    });
  } catch (error) {
    console.error('Error completing multipart upload:', error);
    res.status(500).json({ error: error.message });
  }
});

// 4. Abort Multipart Upload (cleanup)
app.post('/api/abort-multipart', async (req, res) => {
  try {
    const { uploadId, key } = req.body;

    const params = {
      Bucket: BUCKET_NAME,
      Key: key,
      UploadId: uploadId
    };

    await s3.abortMultipartUpload(params).promise();

    res.json({ success: true, message: 'Multipart upload aborted' });
  } catch (error) {
    console.error('Error aborting multipart upload:', error);
    res.status(500).json({ error: error.message });
  }
});

// Serve main page
app.get('/', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
  console.log(`Server running at http://localhost:${PORT}`);
  console.log(`Make sure to set environment variables:`);
  console.log(`AWS_REGION=${process.env.AWS_REGION || 'us-east-1'}`);
  console.log(`S3_BUCKET=${process.env.S3_BUCKET || 'your-bucket-name'}`);
});