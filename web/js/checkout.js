let dList;
let cList;

payhere.onCompleted = function onCompleted(orderId) {
    swal("Success", "Payment completed. OrderID:" + orderId, "success").then(()=>{
        window.location = "index.html";
        sendInvoice(orderId);
    });
};

// Payment window closed
payhere.onDismissed = function onDismissed() {
    // Note: Prompt user to pay again or show an error page
    swal("Warning", "Payment dismissed", "warning");
};

// Error occurred
payhere.onError = function onError(error) {
    // Note: show an error page
    swal("Error", error, "error");
};


async function loadCheckoutData() {
    const response = await fetch("LoadCheckoutData");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            if (responseText.count !== 0) {
                let subTotal = 0;

                responseText.cartList.forEach(item => {
                    subTotal += item.product.price * item.qty;
                });
                const deliveryFee = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(responseText.deliveryFee.price);
                document.getElementById("sub-total").innerHTML = "Rs. " +
                        new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(subTotal);
                document.getElementById("delivery-price").innerHTML = "Rs. " + deliveryFee;
                document.getElementById("delivery-location").innerHTML = responseText.address.city.name;
                document.getElementById("total").innerHTML = "Rs. " +
                        (new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(parseFloat(subTotal) + parseFloat(deliveryFee)));



            } else {
                window.location = "cart.html";
            }
        } else {
            swal("Error", "Please Login!", "error")
                    .then(() => {
                        window.location = "sign-in.html";
                    });
        }
    } else {
        swal("Error", "Somthing went wrong please try again shortly!", "error");
    }
}

async function loadUserAddress() {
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
                                               name="address" value="${item.id}" required onclick="loadAddress(${item.id});"/>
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
                                               name="address" value="${item.id}" required onclick="loadAddress(${item.id});"/>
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
        swal("Error", "Something went wrong. PLease try again shortly.", "error");
    }
}

async function loadAddress(id) {
    const diffAddrChecked = document.getElementById("customCheck3").checked;

    if (!diffAddrChecked) {
        const response = await fetch("loadSippingAddress?id=" + id);

        if (response.ok) {
            const responseText = await response.json();
            if (responseText.status) {

                document.getElementById("addr-edit-id").value = responseText.address.id;
                document.getElementById("first-name").value = responseText.address.firstName;
                document.getElementById("last-name").value = responseText.address.lastName;
                document.getElementById("mobile1").value = responseText.address.mobile1;
                document.getElementById("mobile2").value = responseText.address.mobile2;
                document.getElementById("line1").value = responseText.address.line1;
                document.getElementById("line2").value = responseText.address.line2;

                document.getElementById("province").value = responseText.address.city.district.province.id;
                loadDistrict();
                document.getElementById("district").value = responseText.address.city.district.id;
                loadCity();
                document.getElementById("city").value = responseText.address.city.id;
                disableFields();
            } else {
                swal("Warning", responseText.message, "warning");
            }
        }
    }
}



async function checkout() {
    let diffAddrChecked = document.getElementById("customCheck3").checked;
    let addrId = document.getElementById("addr-edit-id");
    let first_name = document.getElementById("first-name");
    let last_name = document.getElementById("last-name");
    let province = document.getElementById("province");
    let district = document.getElementById("district");
    let city = document.getElementById("city");
    let line1 = document.getElementById("line1");
    let line2 = document.getElementById("line2");
    let mobile1 = document.getElementById("mobile1");
    let mobile2 = document.getElementById("mobile2");

    let data = {
        diffAddrChecked: diffAddrChecked,
        addrId:addrId.value,
        firstName: first_name.value,
        lastName: last_name.value,
        line1: line1.value,
        line2: line2.value,
        mobile1: mobile1.value,
        mobile2: mobile2.value,
        provinceSelect: province.value,
        districtSelect: district.value,
        citySelect: city.value
    };
    let dataJSON = JSON.stringify(data);

    const response = await fetch("CheckOut", {
        method: "POST",
        body: dataJSON,
        header: {
            "Content-Type": "application/json"
        }
    });

    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            console.log(responseText);
            // PayHere Process
            payhere.startPayment(responseText.payhereJson);
            
        } else {
            swal("Error", responseText.message, "error");
        }
    } else {
        swal("Error", "Somthing went wrong Please try again!", "error");
    }
}


async function loadPDC() {
    const response = await fetch("LoadPDC");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            dList = responseText.districtList;
            cList = responseText.cityList;
            const province = document.getElementById("province");
            province.length = 1;
            responseText.provinceList.forEach(item => {
                province.innerHTML += `<option value="${item.id}">${item.name}</option>`;
            });
        } else {
            swal("Error", "Loading Failed. Please Try again shortly.", "error");
        }
    } else {
        swal("Error", "Somthing went wrong. Please try agin shortly.", "error");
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

function disableFields() {
    document.getElementById("first-name").disabled = true;
    document.getElementById("last-name").disabled = true;
    document.getElementById("mobile1").disabled = true;
    document.getElementById("mobile2").disabled = true;
    document.getElementById("line1").disabled = true;
    document.getElementById("line2").disabled = true;
    document.getElementById("province").disabled = true;
    document.getElementById("district").disabled = true;
    document.getElementById("city").disabled = true;
}

function enableFields() {
    document.getElementById("first-name").disabled = false;
    document.getElementById("last-name").disabled = false;
    document.getElementById("mobile1").disabled = false;
    document.getElementById("mobile2").disabled = false;
    document.getElementById("line1").disabled = false;
    document.getElementById("line2").disabled = false;
    document.getElementById("province").disabled = false;
    document.getElementById("district").disabled = false;
    document.getElementById("city").disabled = false;

    document.getElementById("addr-edit-id").value = 0;
    document.getElementById("first-name").value = "";
    document.getElementById("last-name").value = "";
    document.getElementById("mobile1").value = "";
    document.getElementById("mobile2").value = "";
    document.getElementById("line1").value = "";
    document.getElementById("line2").value = "";

    document.getElementById("province").value = 0;
    document.getElementById("district").value = 0;
    document.getElementById("city").value = 0;
    loadPDC();
}

async function sendInvoice(orderId){
    const response = await fetch("SendInvoice?id="+orderId);
    
}