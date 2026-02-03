import requests
import json
import sys

BASE_URL = "http://localhost:8080/api/v1"

def log(msg):
    print(f"[TEST] {msg}")

def login():
    # Login implementation skipped for Auth Bypass testing
    pass

def create_role(token):
    url = f"{BASE_URL}/roles"
    payload = {
        "roleId": "TEST_ROLE_001",
        "roleNm": "Test Integration Role",
        "roleDesc": "Created by Integration Test",
        "useYn": "Y"
    }
    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {token}"
    }
    
    log(f"Creating Role {payload['roleId']}...")
    try:
        response = requests.post(url, json=payload, headers=headers)
        if response.status_code in [200, 201]:
             log("Role created successfully!")
        else:
             log(f"Role creation failed: {response.status_code} {response.text}")
    except Exception as e:
        log(f"Create Role failed: {e}")

def create_dummy_menu(token):
    url = f"{BASE_URL}/admin/menus"
    payload = {
        "menuId": "M1",
        "menuNm": "Test Menu",
        "menuUrl": "/test",
        "sortOrder": 1,
        "useYn": "Y"
    }
    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {token}"
    }
    
    log(f"Creating Dummy Menu... {payload}")
    try:
        response = requests.post(url, json=payload, headers=headers)
        if response.status_code == 200:
            log("Dummy Menu created (or existed).")
        else:
            log(f"Dummy Menu creation status: {response.status_code} {response.text}")
    except Exception as e:
        log(f"Create Dummy Menu failed: {e}")

    # Verify existence
    try:
        get_url = f"{BASE_URL}/admin/menus/M1"
        resp = requests.get(get_url, headers=headers)
        log(f"Get Dummy Menu Status: {resp.status_code}")
        log(f"Get Dummy Menu Body: {resp.text}")
    except Exception as e:
        log(f"Get Dummy Menu verify failed: {e}")

def get_role_menus(token):
    role_id = "TEST_ROLE_001"
    url = f"{BASE_URL}/roles/{role_id}/menus"
    headers = {
        "Authorization": f"Bearer {token}"
    }
    
    log(f"Fetching menus for {role_id}...")
    try:
        response = requests.get(url, headers=headers)
        response.raise_for_status()
        data = response.json()
        menus = data['data']
        log(f"Fetched {len(menus)} top-level menu items.")
        return menus
    except Exception as e:
        log(f"Get Role Menus failed: {e}")
        if 'response' in locals():
            log(f"Response: {response.text}")
        return None

def update_role_permissions(token, menus):
    if not menus:
        log("No menus to update.")
        return

    target_menu = menus[0]
    target_menu['canRead'] = 'Y'
    target_menu['canWrite'] = 'Y'
    target_menu['canDelete'] = 'Y' # Test delete perm too
    
    role_id = "TEST_ROLE_001"
    url = f"{BASE_URL}/roles/{role_id}/menus"
    
    payload = [target_menu]
    
    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {token}"
    }
    
    log(f"Updating permission for menu {target_menu.get('menuId')}...")
    try:
        response = requests.put(url, json=payload, headers=headers)
        response.raise_for_status()
        log("Permissions updated successfully!")
    except Exception as e:
        log(f"Update Permissions failed: {e}")
        if 'response' in locals():
            log(f"Response: {response.text}")

def main():
    token = "DUMMY_TOKEN" 
    
    create_dummy_menu(token)
    create_role(token)
    menus = get_role_menus(token)
    
    if menus: 
        update_role_permissions(token, menus)
        
        # Verify update
        log("Verifying update...")
        menus_after = get_role_menus(token)
        if menus_after:
            first = menus_after[0]
            if first.get('canRead') == 'Y' and first.get('canWrite') == 'Y' and first.get('canDelete') == 'Y':
                log("Verification SUCCESS: Permissions match.")
            else:
                log(f"Verification FAILED: Expected Y/Y/Y, got {first.get('canRead')}/{first.get('canWrite')}/{first.get('canDelete')}")
    else:
        log("No menus found even after seed attempt.")

if __name__ == "__main__":
    main()
