class MultipartUploader {
    constructor() {
        this.file = null;
        this.uploadId = null;
        this.key = null;
        this.parts = [];
        this.chunkSize = 10 * 1024 * 1024; // 10MB chunks
        this.totalChunks = 0;
        this.uploadedChunks = 0;
        this.isUploading = false;
        this.abortController = null;

        this.initializeEventListeners();
    }

    initializeEventListeners() {
        const uploadArea = document.getElementById('uploadArea');
        const fileInput = document.getElementById('fileInput');
        const uploadBtn = document.getElementById('uploadBtn');
        const cancelBtn = document.getElementById('cancelBtn');

        // File selection
        uploadArea.addEventListener('click', () => fileInput.click());
        fileInput.addEventListener('change', (e) => this.handleFileSelect(e.target.files[0]));

        // Drag and drop
        uploadArea.addEventListener('dragover', (e) => {
            e.preventDefault();
            uploadArea.classList.add('dragover');
        });

        uploadArea.addEventListener('dragleave', () => {
            uploadArea.classList.remove('dragover');
        });

        uploadArea.addEventListener('drop', (e) => {
            e.preventDefault();
            uploadArea.classList.remove('dragover');
            this.handleFileSelect(e.dataTransfer.files[0]);
        });

        // Upload controls
        uploadBtn.addEventListener('click', () => this.startUpload());
        cancelBtn.addEventListener('click', () => this.cancelUpload());
    }

    handleFileSelect(file) {
        if (!file) return;

        this.file = file;
        this.totalChunks = Math.ceil(file.size / this.chunkSize);

        // Display file info
        document.getElementById('fileName').textContent = `Name: ${file.name}`;
        document.getElementById('fileSize').textContent = `Size: ${this.formatFileSize(file.size)}`;
        document.getElementById('fileType').textContent = `Type: ${file.type || 'Unknown'}`;
        document.getElementById('fileInfo').style.display = 'block';

        // Enable upload button
        document.getElementById('uploadBtn').disabled = false;

        this.showMessage(`File selected: ${file.name} (${this.totalChunks} chunks)`, 'info');
    }

    async startUpload() {
        if (!this.file || this.isUploading) return;

        try {
            this.isUploading = true;
            this.abortController = new AbortController();

            document.getElementById('uploadBtn').disabled = true;
            document.getElementById('cancelBtn').disabled = false;
            document.getElementById('progressContainer').style.display = 'block';

            this.showMessage('Initiating multipart upload...', 'info');

            // Step 1: Initiate multipart upload
            const initResponse = await axios.post('/api/initiate-multipart', {
                fileName: this.file.name,
                fileType: this.file.type
            });

            this.uploadId = initResponse.data.uploadId;
            this.key = initResponse.data.key;
            this.parts = [];
            this.uploadedChunks = 0;

            this.showMessage(`Upload initiated. Upload ID: ${this.uploadId}`, 'info');

            // Step 2: Upload each chunk
            for (let i = 0; i < this.totalChunks; i++) {
                if (!this.isUploading) break; // Check if cancelled

                await this.uploadChunk(i + 1);
                this.uploadedChunks++;
                this.updateProgress();
            }

            if (this.isUploading) {
                // Step 3: Complete multipart upload
                this.showMessage('Completing multipart upload...', 'info');
                await this.completeUpload();
            }

        } catch (error) {
            console.error('Upload failed:', error);
            this.showMessage(`Upload failed: ${error.message}`, 'error');
            await this.abortUpload();
        } finally {
            this.resetUploadState();
        }
    }

    async uploadChunk(partNumber) {
        const start = (partNumber - 1) * this.chunkSize;
        const end = Math.min(start + this.chunkSize, this.file.size);
        const chunk = this.file.slice(start, end);

        // Get presigned URL for this part
        const urlResponse = await axios.post('/api/presigned-part', {
            uploadId: this.uploadId,
            partNumber: partNumber,
            key: this.key
        });

        // Upload the chunk
        const uploadResponse = await axios.put(urlResponse.data.presignedUrl, chunk, {
            headers: {
                'Content-Type': this.file.type
            },
            signal: this.abortController.signal,
            onUploadProgress: (progressEvent) => {
                const chunkProgress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
                document.getElementById('chunkProgress').textContent =
                    `Uploading chunk ${partNumber}/${this.totalChunks}: ${chunkProgress}%`;
            }
        });

        // Store part info for completion
        this.parts.push({
            ETag: uploadResponse.headers.etag,
            PartNumber: partNumber
        });

        this.showMessage(`Chunk ${partNumber}/${this.totalChunks} uploaded`, 'info');
    }

    async completeUpload() {
        const response = await axios.post('/api/complete-multipart', {
            uploadId: this.uploadId,
            key: this.key,
            parts: this.parts
        });

        this.showMessage(`Upload completed successfully! File uploaded to: ${response.data.key}`, 'success');
    }

    async cancelUpload() {
        this.isUploading = false;

        if (this.abortController) {
            this.abortController.abort();
        }

        if (this.uploadId && this.key) {
            try {
                await this.abortUpload();
                this.showMessage('Upload cancelled successfully', 'info');
            } catch (error) {
                this.showMessage(`Error cancelling upload: ${error.message}`, 'error');
            }
        }

        this.resetUploadState();
    }

    async abortUpload() {
        if (this.uploadId && this.key) {
            await axios.post('/api/abort-multipart', {
                uploadId: this.uploadId,
                key: this.key
            });
        }
    }

    updateProgress() {
        const percentage = Math.round((this.uploadedChunks / this.totalChunks) * 100);
        document.getElementById('progressFill').style.width = `${percentage}%`;
        document.getElementById('progressText').textContent = `${percentage}% (${this.uploadedChunks}/${this.totalChunks} chunks)`;
    }

    resetUploadState() {
        this.isUploading = false;
        this.uploadId = null;
        this.key = null;
        this.parts = [];
        this.uploadedChunks = 0;
        this.abortController = null;

        document.getElementById('uploadBtn').disabled = false;
        document.getElementById('cancelBtn').disabled = true;
        document.getElementById('chunkProgress').textContent = '';
    }

    formatFileSize(bytes) {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }

    showMessage(message, type = 'info') {
        const messagesDiv = document.getElementById('messages');
        const messageElement = document.createElement('div');
        messageElement.className = type;
        messageElement.textContent = `${new Date().toLocaleTimeString()}: ${message}`;
        messagesDiv.appendChild(messageElement);
        messagesDiv.scrollTop = messagesDiv.scrollHeight;

        console.log(`[${type.toUpperCase()}] ${message}`);
    }
}

// Initialize the uploader when the page loads
document.addEventListener('DOMContentLoaded', () => {
    new MultipartUploader();
});