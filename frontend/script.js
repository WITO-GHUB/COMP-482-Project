const fileInput = document.getElementById("fileInput");
const fileInfo = document.getElementById("fileInfo");

fileInput.addEventListener("change", function () {
    console.log("A file was selected!");

    const file = fileInput.files[0];
    console.log(file);

    if (file) {
        const fileName = file.name;
        const fileSize = file.size;

        fileInfo.textContent = "File size: " + fileSize + " bytes";
    } else {
        fileInfo.textContent = "";
    }
});