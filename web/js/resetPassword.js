async function resetPassword() {
    const data = {
        code: document.getElementById("verification").value,
        newPassword: document.getElementById("password").value
    };

    const response = await fetch(
            "http://localhost:8080/ARK/ResetPassword", {
                method: "POST",
                body: JSON.stringify(data),
                header: {"Content-Type": "application/json"}
            });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            window.location = "sign-in.html";
        } else {
            swal("Warning", responseText.message, "warning");
        }
    } else {
        swal("Failed to reset password. Please try again.", "error");
    }
}