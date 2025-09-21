# S3 Multipart Upload Demo

A complete demo application for uploading large files to AWS S3 using multipart upload with presigned URLs.

## Features

- ✅ Multipart upload for large files (any size)
- ✅ Progress tracking for each chunk
- ✅ Upload cancellation
- ✅ Drag & drop file selection
- ✅ Error handling and cleanup
- ✅ No file size limits (browser memory efficient)

## Setup

### 1. Install Dependencies
```bash
cd /Users/vkumar64/Desktop/s3-multipart-upload
npm install
```

### 2. Configure AWS
```bash
# Login using your existing method
aws-azure-login

# Or set environment variables
cp .env.example .env
# Edit .env with your AWS settings
```

### 3. Update S3 Bucket
Edit `server.js` and change:
```javascript
const BUCKET_NAME = process.env.S3_BUCKET || 'your-actual-bucket-name';
```

### 4. Set S3 CORS Policy
Add this CORS policy to your S3 bucket:
```json
[
  {
    "AllowedHeaders": ["*"],
    "AllowedMethods": ["PUT", "POST"],
    "AllowedOrigins": ["http://localhost:3000"],
    "ExposeHeaders": ["ETag"]
  }
]
```

## Usage

### 1. Start the Server
```bash
npm start
```

### 2. Open Browser
Navigate to: http://localhost:3000

### 3. Upload Files
- Drag & drop or click to select files
- Click "Start Upload"
- Monitor progress in real-time
- Cancel if needed

## How It Works

### Backend Flow
1. **Initiate**: `POST /api/initiate-multipart` - Creates multipart upload
2. **Upload Parts**: `POST /api/presigned-part` - Gets presigned URL for each chunk
3. **Complete**: `POST /api/complete-multipart` - Finalizes the upload
4. **Abort**: `POST /api/abort-multipart` - Cancels upload if needed

### Frontend Flow
1. Split file into 10MB chunks
2. Upload each chunk using presigned URLs
3. Track ETags for each uploaded part
4. Complete multipart upload with all parts

## Configuration

- **Chunk Size**: 10MB (configurable in `app.js`)
- **Presigned URL Expiry**: 1 hour (configurable in `server.js`)
- **Region**: us-east-1 (configurable via environment)

## Testing with Large Files

The app handles files of any size efficiently:
- 100MB file = 10 chunks
- 1GB file = 100 chunks
- 10GB file = 1000 chunks

No browser memory issues since it processes chunks individually.

## Troubleshooting

### AWS Credentials
```bash
aws sts get-caller-identity
```

### S3 Permissions
Ensure your role/user has:
- s3:CreateMultipartUpload
- s3:UploadPart
- s3:CompleteMultipartUpload
- s3:AbortMultipartUpload

### CORS Issues
Add localhost:3000 to your S3 bucket CORS policy.