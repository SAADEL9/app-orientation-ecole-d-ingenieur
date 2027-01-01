output "public_ip" {
  description = "Static public IP of the VM."
  value       = azurerm_public_ip.main.ip_address
}

output "dns_target" {
  description = "Value for the DNS A record."
  value       = azurerm_public_ip.main.ip_address
}

output "ssh_command" {
  description = "SSH command to reach the VM."
  value       = "ssh ${var.admin_username}@${azurerm_public_ip.main.ip_address}"
}

output "vm_name" {
  description = "VM name (for AZURE_RESOURCE_GROUP / AZURE_VM_NAME GitHub variables)."
  value       = azurerm_linux_virtual_machine.main.name
}

output "rg_name" {
  description = "Resource group name."
  value       = azurerm_resource_group.main.name
}

output "deploy_client_id" {
  description = "User-assigned managed identity client ID for the GitHub secret AZURE_CLIENT_ID."
  value       = azurerm_user_assigned_identity.deploy.client_id
}
