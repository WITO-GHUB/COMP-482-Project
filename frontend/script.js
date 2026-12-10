const fileInput = document.getElementById("fileInput");
const fileDetails = document.getElementById("fileDetails");
const fileName = document.getElementById("fileName");
const fileSize = document.getElementById("fileSize");
const fileType = document.getElementById("fileType");
const compressButton = document.getElementById("compressButton"); 
const decompressButton = document.getElementById("decompressButton"); 
const downloadButton = document.getElementById("downloadButton");
const statusMessage = document.getElementByID("statusMessage");
let processedFile = null;
let downloadFileName = "";

fileInput.addEventListener("change", function () {
    hideCompressionResults();
    
    const file = fileInput.files[0];

    if (file) {
        fileName.textContent = file.name;
        fileSize.textContent = "File Size: " + file.size.toLocaleString() + " bytes";
        fileType.textContent = "Type: " + (file.type || "Unknown");

        fileDetails.hidden = false;
    } else {
        fileDetails.hidden = true;
    }
});


compressButton.addEventListener("click", async function() {
        const file = fileInput.files[0]; 
        if (!file) return; 
    
        //backend communication
        const response = await fetch("/compress", {
            method: "POST",
            body: file
        });
    

        if (!response.ok) return;
    
        //retrieves compressed data and stores it
        processedFile = await response.blob();
        downloadFileName = file.name + ".huff";
    
        showCompressionResults(file.size, processedFile.size);
});

decompressButton.addEventListener("click", async function() {
        const file = fileInput.files[0]; 
        if (!file) return; 
    
        //backend communication
        const response = await fetch("/decompress", {
            method: "POST",
            body: file
        });
    
        if (!response.ok) return;
    
        //retreives decompressed data and stores it
        processedFile = await response.blob();
        downloadFileName = file.name.replace(".huff", ".txt");
    
        hideCompressionResults();
});

downloadButton.addEventListener("click", function() {
    if (!processedFile) return; //if no file has been successfully compressed/decompressed, then exit

    //temporary download link for processed file
    const link = document.createElement("a");
    link.href = URL.createObjectURL(processedFile);
    link.download = downloadFileName;
    link.click(); //triggers download when download button is clicked

    URL.revokeObjectURL(link.href); //clears out temporary link from memory
});

// Sends uploaded file to backend
async function sendBackend(route, file, outputName) {
    try {
        const response = await fetch(route, {method: "POST", body: file});
        if (!response.ok) {
            statusMessage.textcontent = await response.text(); // Error message
            return;
        }

        const blob = await response.blob(); //Binary large object aka blob
        downloadBlob(blob, outputName);
        statusMessage.textContent = file.size + " bytes \u2192 " + blob.size + " bytes (" + outputName + ")";
    } catch (error) {
        statusMessage.textContent = "Server error"
    }
}

function downloadBlob(blob, fileName){
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    link.click();
    URL.revokeObjectURL(url);
}
        

function showCompressionResults(originalSize, compressedSize) {
    const results = document.getElementById("compressionResults");
    const status = document.getElementById("compressionStatus");
    const size = document.getElementById("compressedSize");
    const reductionText = document.getElementById("sizeReduction");

    const reduction = originalSize > 0
        ? ((originalSize - compressedSize) / originalSize) * 100
        : 0;

    status.textContent = "Compression Complete!";
    size.textContent = compressedSize.toLocaleString() + " bytes";
    reductionText.textContent = reduction.toFixed(1) + "%";

    results.hidden = false;
}

function hideCompressionResults() {
    document.getElementById("compressionResults").hidden = true;
}
