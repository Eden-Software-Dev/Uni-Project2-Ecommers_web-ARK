function pageLoad() {
    loadPDC();
    loadUserData();
    loadAllAddress();
}

function imagePreview() {
    const imgInput = document.getElementById("avatarInput");
    const preview = document.getElementById("avatarPreview");

    const file = imgInput.files[0];
    if (!file)
        return;

    const reader = new FileReader();
    reader.onload = (evt) => {
        preview.src = evt.target.result;
    };
    reader.readAsDataURL(file);
}
;


let dList;
let cList;
async function loadPDC() {
    console.log("LOAD");
    const response = await fetch("LoadPDC");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            dList = responseText.districtList;
            cList = responseText.cityList;
            const province = document.getElementById("province");
            province.length = 1;
            responseText.provinceList.forEach(item => {
                const option = document.createElement("option");
                option.value = item.id;
                option.innerHTML = item.name;
                province.appendChild(option);
            });
        } else {
            swal("Error","Loading Failed. Please Try again shortly.","error");
        }
    } else {
        swal("Error","Somthing went wrong. Please try agin shortly.","error");
    }
}

function loadDistrict() {
    const provinceId = document.getElementById("province").value;
    const district = document.getElementById("district");

    district.length = 1;
    dList.forEach(item => {
        if (item.province.id === provinceId) {
            const option = document.createElement("option");
            option.value = item.id;
            option.innerHTML = item.name;
            district.appendChild(option);
        }
    });
}

function loadCity() {
    const districtId = document.getElementById("district").value;
    const city = document.getElementById("city");
    city.length = 1;
    cList.forEach(item => {
        if (item.district.id === districtId) {
            const option = document.createElement("option");
            option.value = item.id;
            option.innerHTML = item.name;
            city.appendChild(option);
        }
    });
}

async function loadUserData() {
    const response = await fetch("LoadUserData");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            document.getElementById("firstName").value = responseText.user.first_name;
            document.getElementById("lastName").value = responseText.user.last_name;
            document.getElementById("email").value = responseText.user.email;
            document.getElementById("avatarPreview").src = "img\\user-img\\" + responseText.user.id + "\\user.png";
        } else {
            swal("Error","Failed to load User Data. Please try again later.","error");
        }
    }
}

async function updateUserData() {
    const form = new FormData();
    form.append("firstName", document.getElementById("firstName").value);
    form.append("lastName", document.getElementById("lastName").value);
    form.append("image", document.getElementById("avatarInput").files[0]);

    const response = await fetch("UpdateUserData", {
        method: "POST",
        body: form
    });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success",responseText.message,"success");
            window.location.reload();
        } else {
            swal("Warning",responseText.message,"warning");
        }
    }
}

async function addNewAddress() {
    const data = {
        addrTitle: document.getElementById("addr-title").value,
        firstName: document.getElementById("addr-first-name").value,
        lastName: document.getElementById("addr-last-name").value,
        mobile1: document.getElementById("mobile1").value,
        mobile2: document.getElementById("mobile2").value,
        line1: document.getElementById("addr-line1").value,
        line2: document.getElementById("addr-line2").value,
        city: document.getElementById("city").value,
        district: document.getElementById("district").value,
        province: document.getElementById("province").value
    };
    const dataJson = JSON.stringify(data);

    const response = await fetch("AddNewAddress", {
        method: "POST",
        body: dataJson,
        header: {"ContentType": "application/json"}
    });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success",responseText.message,"success");
            window.location.reload();
        } else {
            swal("Warning",responseText.message,"success");
        }
    } else {
        swal("Error","Something went wrong. Please try again shortly!","error");
    }
}

async function loadAllAddress() {
    const response = await fetch("LoadAllAddress", {method: "POST"});
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            const addressBox = document.getElementById("address-box");
            addressBox.innerHTML = "";
            responseText.addressList.forEach(item => {
                if (item.addrDefault === 1) {
                    addressBox.innerHTML += `<div class="col-lg-4">
                                    <label class="w-100 position-relative" >
                                        <input class="form-check-input position-absolute top-0 end-0 m-3" type="radio"
                                               name="address" value="${item.id}" required />
                                        <div class="card address-card h-100 p-3">
                                            <h5 class="card-title mb-2 text-warning" id="all-addr-title">${item.title}</h5>
                                                <span id="all-addr-first-name">${item.firstName}</span>
                                                <span id="all-addr-last-name">${item.lastName}</span>
                                       
                                            <span id="all-addr-mobile1">${item.mobile1}</span>
                                            <span id="all-addr-mobile2">${item.mobile2}</span>
                                            <span id="all-addr-line1">${item.line1}</span>
                                            <span id="all-addr-line2">${item.line2}</span>
                                            <span id="all-addr-city">${item.city.name}</span>
                                            <span id="all-addr-district">${item.city.district.name}</span>
                                            <span id="all-addr-province">${item.city.district.province.name}</span>
                                        </div>
                                    </label>
                                </div>`;
                } else {
                    addressBox.innerHTML += `<div class="col-lg-4">
                                    <label class="w-100 position-relative" >
                                        <input class="form-check-input position-absolute top-0 end-0 m-3" type="radio"
                                               name="address" value="${item.id}" required />
                                        <div class="card address-card h-100 p-3">
                                            <h5 class="card-title mb-2" id="all-addr-title">${item.title}</h5>
                                                <span id="all-addr-first-name">${item.firstName}</span>
                                                <span id="all-addr-last-name">${item.lastName}</span>
                                            
                                            <span id="all-addr-mobile1">${item.mobile1}</span>
                                            <span id="all-addr-mobile2">${item.mobile2}</span>
                                            <span id="all-addr-line1">${item.line1}</span>
                                            <span id="all-addr-line2">${item.line2}</span>
                                            <span id="all-addr-city">${item.city.name}</span>
                                            <span id="all-addr-district">${item.city.district.name}</span>
                                            <span id="all-addr-province">${item.city.district.province.name}</span>
                                        </div>
                                    </label>
                                </div>`;
                }
            });

        } else {
            if (responseText.message === "1") {
                window.location = "sign-in.html";
            }
        }
    } else {
        swal("Error","Something went wrong. PLease try again shortly.","error");
    }
}

async function setDefaultAddress() {
    const checkedAddr = document.querySelector('input[name="address"]:checked');

    if (checkedAddr !== null) {

        const addrId = checkedAddr.value;
        const response = await fetch("SetDefaultAddress?id=" + addrId);

        if (response.ok) {
            const responseText = await response.json();
            if (responseText.status) {
                swal("Success",responseText.message,"success");
                loadAllAddress();
            } else {
                swal("Warning",responseText.message,"warning");
            }
        } else {
            swal("Error","Something went wrong. Please try again shortly","error");
        }

    } else {
        swal("Error","Select a Address to set as Default Address","error");
    }
}

async function editAddress() {
    const checkedEditAddr = document.querySelector('input[name="address"]:checked');

    if (checkedEditAddr !== null) {

        const form = new FormData();
        form.append("addrId", checkedEditAddr.value);

        const response = await fetch("EditAddress", {
            method: "POST",
            body: form
        });

        if (response.ok) {
            const responseText = await response.json();
            if (responseText.status) {

                document.getElementById("addr-edit-id").value = responseText.address.id;
                document.getElementById("addr-title").value = responseText.address.title;
                document.getElementById("addr-first-name").value = responseText.address.firstName;
                document.getElementById("addr-last-name").value = responseText.address.lastName;
                document.getElementById("mobile1").value = responseText.address.mobile1;
                document.getElementById("mobile2").value = responseText.address.mobile2;
                document.getElementById("addr-line1").value = responseText.address.line1;
                document.getElementById("addr-line2").value = responseText.address.line2;
                
                document.getElementById("province").value = responseText.address.city.district.province.id;
                loadDistrict();
                document.getElementById("district").value = responseText.address.city.district.id;
                loadCity();
                document.getElementById("city").value = responseText.address.city.id;
                
                document.getElementById("updateBtn").style.display = "block";
                document.getElementById("addNewBtn").style.display = "none";
            } else {
                swal("Warning",responseText.message,"warning");
            }
        } else {
            swal("Error","Something went wrong. Please try again shortly","error");
        }

    } else {
        swal("Error","Select a Address to set as Default Address","error");
    }
}

async function updateAddress() {
    const data = {
        addrId: document.getElementById("addr-edit-id").value,
        addrTitle: document.getElementById("addr-title").value,
        firstName: document.getElementById("addr-first-name").value,
        lastName: document.getElementById("addr-last-name").value,
        mobile1: document.getElementById("mobile1").value,
        mobile2: document.getElementById("mobile2").value,
        line1: document.getElementById("addr-line1").value,
        line2: document.getElementById("addr-line2").value,
        city: document.getElementById("city").value,
        district: document.getElementById("district").value,
        province: document.getElementById("province").value
    };
    const dataJson = JSON.stringify(data);
    console.log(dataJson);
    const response = await fetch("UpdateAddress", {
        method: "POST",
        body: dataJson,
        header: {"ContentType": "application/json"}
    });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success",responseText.message,"success");
            window.location.reload();
        } else {
            swal("Warning",responseText.message,"warning");
        }
    } else {
        swal("Error","Something went wrong. Please try again shortly!","error");
    }
}