async function loadUsers(){
    const response = await fetch("AdminLoadUsers",{method:"POST"});
    if (response.ok) {
        const responseText = await response.json();
        if (responseText.status) {
            console.log(responseText.userList);
            const user_container = document.getElementById("user-container");
            user_container.innerHTML = "";
            
            responseText.userList.forEach(item =>{
                user_container += `
                <tr>
                      <td>
                        <div class="d-flex px-2 py-1">
                          <div class="d-flex flex-column justify-content-center">
                            <h6 class="mb-0 text-sm">${item.id}</h6>
                          </div>
                        </div>
                          <div class="d-flex px-2 py-1">
                          <div class="d-flex flex-column justify-content-center">
                            <h6 class="mb-0 text-sm">${item.first_name} ${item.last_name}</h6>
                          </div>
                        </div>
                      </td>
                      <td>
                        <p class="text-xs font-weight-bold mb-0">${item.email}</p>
                      </td>
                      <td class="align-middle text-center">
                        <span class="text-secondary text-xs font-weight-bold">${item.reg_date}</span>
                      </td>
                      <td class="align-middle text-center text-sm">` 
                        if (item.user_status.status === "Active") {
                            `<span class="badge badge-sm bg-gradient-success">Active</span>`
                        }else{
                            `<span class="badge badge-sm bg-gradient-danger">Deactive</span>`
                        }`
                        
                        
                      </td>
                      <td class="align-middle">
                        <a href="javascript:;" class="text-secondary font-weight-bold text-xs" data-toggle="tooltip" onclick="editUser(${item.id});" data-original-title="Edit user">
                          Edit
                        </a>
                      </td>
                    </tr>
`;
            });
        } else {
            if (responseText.message === 405) {
                window.location = "admin-sign-in.html";
            }
        }
    }
}

async function editUser(id){
    
}