
async function signIn() {
    document.getElementById("loginBtn").disabled = true;
    const user = {
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    };

    const response = await fetch(
            "http://localhost:8080/ARK/SignIn",
            {
                method: "POST",
                body: JSON.stringify(user),
                header: {"Content-Type": "application/json"}
            }
    );

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            document.getElementById("spinner").style.display = "block";
            swal("Success", responseText.message, "success")
                    .then(() => {
                        window.location = "index.html";
                    });
        } else {
            document.getElementById("message").innerHTML = responseText.message;
        }
    } else {
        swal("Error","Failed to login. Please try again.","error");
    }
    
    document.getElementById("loginBtn").disabled = false;
}

async function forgotPassword() {
    const data = {
        email: document.getElementById("email").value
    };

    const response = await fetch(
            "http://localhost:8080/ARK/ForgotPassword", {
                method: "POST",
                body: JSON.stringify(data),
                header: {"Content-Type": "application/json"}
            });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success")
                    .then(() => {
                        window.location = "forgot-password.html";
                    });
        } else {
            document.getElementById("message").innerHTML = responseText.message;
        }
    }
}
