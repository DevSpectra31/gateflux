UPDATE management_users
SET password_hash = '$2b$10$Rhl3QRc/nwltnN0NsAjilua9OsyJJ1arAU04G//HTvmL65D.Y1qY.',
    enabled = TRUE,
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'platform-admin';


UPDATE management_users
SET password_hash = '$2b$10$7Swn3S7CsqIWUuuCWXuNwu.zRSa.pSDKLHZo.HWzOgcPsrLVf39F.',
    enabled = TRUE,
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'gateway-service';