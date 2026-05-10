import base64
import urllib.request
import json
import os

mermaid_code = """
graph TD
    Start([App Launch]) --> Splash[Splash Screen]
    Splash --> |Check Auth| Login[Login Screen]
    Splash --> |If Logged In| Dashboard[Dashboard Screen]
    Login --> |Success| Dashboard
    
    Dashboard --> BottomNav{Bottom Navigation}
    BottomNav --> |Tab 1| Dashboard
    BottomNav --> |Tab 2| AssetList[Asset List Screen]
    BottomNav --> |Tab 3| IssueLog[Issue Log Screen]
    BottomNav --> |Tab 4| Report[Report Screen]
    
    Dashboard --> |Start Audit| HealthCheck[Health Check Wizard]
    Dashboard --> |View Repairs| RepairList[Repair List Screen]
    
    AssetList --> |Add New| AddEditAsset[Add/Edit Asset Screen]
    AssetList --> |Select Asset| AssetDetail[Asset Detail Screen]
    AssetDetail --> |Edit| AddEditAsset
    
    HealthCheck --> |Next Asset| HealthCheck
    HealthCheck --> |Finish| Dashboard
    
    IssueLog --> |Report New Issue| ReportIssue([Report Issue Form])
    RepairList --> |Update Status| UpdateRepair([Update Repair Status])
"""

# Encode mermaid code to base64
base64_bytes = base64.b64encode(mermaid_code.encode("utf-8"))
base64_string = base64_bytes.decode("utf-8")

# Fetch image from mermaid.ink
url = f"https://mermaid.ink/img/{base64_string}"

try:
    urllib.request.urlretrieve(url, "workflow_diagram.png")
    print("Successfully downloaded workflow_diagram.png")
except Exception as e:
    print(f"Failed to download diagram: {e}")
