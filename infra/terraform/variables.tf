variable "location" {
  description = "Azure region for all resources."
  type        = string
  default     = "switzerlandnorth"
}

variable "project_name" {
  description = "Short lowercase prefix used in resource names."
  type        = string
  default     = "masari"

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{1,15}$", var.project_name))
    error_message = "project_name must be 2-16 lowercase letters, digits or hyphens, starting with a letter."
  }
}

variable "vm_size" {
  description = "Azure VM size. 8 GB RAM recommended for the Compose stack."
  type        = string
  default     = "Standard_B2as_v2"
}

variable "admin_username" {
  description = "Linux admin and deploy user."
  type        = string
  default     = "masari"

  validation {
    condition     = can(regex("^[a-z][a-z0-9_-]{0,31}$", var.admin_username))
    error_message = "admin_username must start with a lowercase letter and contain only lowercase letters, digits, underscores or hyphens (max 32 chars)."
  }
}

variable "ssh_public_key_path" {
  description = "Path to the public key allowed to SSH into the VM."
  type        = string
  default     = "~/.ssh/masari_deploy.pub"
}

variable "ssh_allowed_cidr" {
  description = "CIDR allowed to reach port 22 (your public IP, e.g. 203.0.113.10/32)."
  type        = string

  validation {
    condition     = can(cidrhost(var.ssh_allowed_cidr, 0))
    error_message = "ssh_allowed_cidr must be a valid CIDR block such as 203.0.113.10/32."
  }
}

variable "os_disk_size_gb" {
  description = "OS disk size in GB."
  type        = number
  default     = 30
}

variable "enable_auto_shutdown" {
  description = "Shut the VM down every day to save credit."
  type        = bool
  default     = true
}

variable "auto_shutdown_time" {
  description = "Daily shutdown time as HHMM (24h)."
  type        = string
  default     = "2300"

  validation {
    condition     = can(regex("^([01][0-9]|2[0-3])[0-5][0-9]$", var.auto_shutdown_time))
    error_message = "auto_shutdown_time must be HHMM, for example 2300."
  }
}

variable "auto_shutdown_tz" {
  description = "Windows timezone name used by the auto-shutdown schedule."
  type        = string
  default     = "Morocco Standard Time"
}

variable "tags" {
  description = "Extra tags applied to created resources."
  type        = map(string)
  default     = {}
}
