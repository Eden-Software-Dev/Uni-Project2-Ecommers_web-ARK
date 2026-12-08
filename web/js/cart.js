function headerLoad() {
    checkCartCount();
    loadCartItem();
}

async function checkCartCount() {
    const response = await fetch("CheckCartCount");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            document.getElementById("cart-count").innerHTML = "( " + responseText.count + " )";
        }
    }
}


async function addToCart(id, q) {
    const prId = id.dataset.id;
    let isInCart = false;

    if (window.location.pathname === "/ARK/cart.html") {
        isInCart = true;
    }
    let qty = q;
    if (qty === undefined) {
        qty = document.getElementById("qty").value;
    }
    const response = await fetch("AddToCart?pId=" + prId + "&qty=" + qty + "&isInCart=" + isInCart);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            if (!isInCart) {
                swal("Success", responseText.message, "success").then(() => {
                    checkCartCount();
                    loadCartItem();
                });

            } else {
                checkCartCount();
                loadCartItem();
            }
        } else {
            swal("Warning", responseText.message, "warning").then(() => {
                checkCartCount();
                loadCartItem();
            });

        }
    }
}

async function loadCartItem() {
    const response = await fetch("LoadCartItem");
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            //load Items
            if (responseText.count !== 0) {

                let subTotal = 0;

                const cart_item_area = document.getElementById("cart-item-area");
                cart_item_area.innerHTML = "";
                responseText.cartList.forEach(item => {
                    subTotal += item.product.price * item.qty;
                    cart_item_area.innerHTML += `<tr>
                                            <td class="cart_product_img">
                                                <a href="#"><img src="img/product-img/${item.product.id}/image1.png" alt="Product"></a>
                                            </td>
                                            <td class="cart_product_desc">
                                                <h5>${item.product.title}</h5>
                                            </td>
                                            <td class="price">
                                                <span>${"Rs. " + new Intl.NumberFormat(
                            "en-US", {minimumFractionDigits: 2}).format((item.product.price * item.qty))}</span>
                                            </td>
                                            <td class="qty row">
                                                <div class="qty-btn d-flex">
                                                    <p>Qty</p>
                                                    <div class="quantity">
  <span class="qty-minus" onclick="
    var effect = document.getElementById('qty3');
    var qty = parseInt(effect.value);
    if (!isNaN(qty) && qty > 1) {
      effect.value = qty - 1;
      addToCart(effect, effect.value);
    }
    return false;">
    <i class="fa fa-minus" aria-hidden="true"></i>
  </span>

  <input type="number" class="qty-text" id="qty3" step="1" min="1" max="300"
         name="quantity" value="${item.qty}"
         oninput="addToCart(this, this.value);" data-id="${item.product.id}">

  <span class="qty-plus" onclick="
    var effect = document.getElementById('qty3');
    var qty = parseInt(effect.value);
    if (!isNaN(qty) && qty < 300) {
      effect.value = qty + 1;
      addToCart(effect, effect.value);
    }
    return false;">
    <i class="fa fa-plus" aria-hidden="true"></i>
  </span>
</div>

                                                </div>
                <button class="btn btn-outline-danger ml-1" onclick="removeFromCart(${item.id})">&times;</button>
                                            </td>
                                        </tr>`;
                });
                const deliveryFee = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(responseText.deliveryFee.price);
                document.getElementById("sub-total").innerHTML = "Rs. " +
                        new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(subTotal);
                document.getElementById("delivery-price").innerHTML = "Rs. " + deliveryFee;
                if (responseText.hasUser) {
                    document.getElementById("delivery-location").innerHTML = responseText.address.city.name;
                } else {
                    document.getElementById("delivery-location").innerHTML = "Kalutara";
                }
                document.getElementById("total").innerHTML = "Rs. " +
                        (new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(parseFloat(subTotal) + parseFloat(deliveryFee)));

            } else {
                document.getElementById("sub-total").innerHTML = "Rs. 0.00";
                document.getElementById("delivery-price").innerHTML = "Rs. 0.00";
                document.getElementById("delivery-location").innerHTML = "";
                document.getElementById("total").innerHTML = "Rs. 0.00";
            }
        }
    } else {
        swal("Error", "Something went wrong. Please try again shortly!", "error");
    }
}

async function removeFromCart(cid) {
    const response = await fetch("RemoveFromCart?cid=" + cid);
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            swal("Success", responseText.message, "success")
                    .then(() => {
                        window.location.reload();
                    });
        } else {
            swal("Error", responseText.message, "error");
        }
    } else {
        swal("Error", "Something went wrong. Please try again shortly!", "error");
    }
}