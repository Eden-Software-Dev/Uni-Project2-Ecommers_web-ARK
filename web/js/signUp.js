async function signUp() {
    document.getElementById("signupBtn").disabled = true;
    const user = {
        firstName: document.getElementById("firstName").value,
        lastName: document.getElementById("lastName").value,
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    };

    const response = await fetch(
            "http://localhost:8080/ARK/SignUp",
            {
                method: "POST",
                body: JSON.stringify(user),
                header: {"Content-Type": "application/json"}
            }
    );

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success")
                    .then(() => {
                        window.location = "index.html";
                    });

        } else {
            document.getElementById("message").innerHTML = responseText.message;
        }
    }
    
    document.getElementById("signupBtn").disabled = false;
}
