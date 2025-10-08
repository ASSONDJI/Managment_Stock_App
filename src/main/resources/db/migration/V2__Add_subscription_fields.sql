-- Add subscription management fields to tenants table
ALTER TABLE tenants
ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE,
ADD COLUMN trial_start_date TIMESTAMP,
ADD COLUMN trial_end_date TIMESTAMP,
ADD COLUMN subscription_start_date TIMESTAMP,
ADD COLUMN subscription_end_date TIMESTAMP,
ADD COLUMN max_users INTEGER DEFAULT 1,
ADD COLUMN max_products INTEGER DEFAULT 50,
ADD COLUMN max_customers INTEGER DEFAULT 100,
ADD COLUMN max_invoices_per_month INTEGER DEFAULT 50,
ADD COLUMN advanced_reporting BOOLEAN NOT NULL DEFAULT FALSE,
ADD COLUMN api_access BOOLEAN NOT NULL DEFAULT FALSE,
ADD COLUMN priority_support BOOLEAN NOT NULL DEFAULT FALSE;

-- Update existing tenants to have TRIAL plan and set default limits
UPDATE tenants
SET subscription_plan = 'TRIAL',
    trial_start_date = CURRENT_TIMESTAMP,
    trial_end_date = CURRENT_TIMESTAMP + INTERVAL '14 days',
    max_users = 1,
    max_products = 10,
    max_customers = 25,
    max_invoices_per_month = 10,
    advanced_reporting = FALSE,
    api_access = FALSE,
    priority_support = FALSE
WHERE subscription_plan IS NULL OR subscription_plan = '';

-- Add comments for documentation
COMMENT ON COLUMN tenants.active IS 'Whether the tenant account is active';
COMMENT ON COLUMN tenants.trial_start_date IS 'When the trial period started';
COMMENT ON COLUMN tenants.trial_end_date IS 'When the trial period ends';
COMMENT ON COLUMN tenants.subscription_start_date IS 'When the paid subscription started';
COMMENT ON COLUMN tenants.subscription_end_date IS 'When the current subscription expires';
COMMENT ON COLUMN tenants.max_users IS 'Maximum number of users allowed';
COMMENT ON COLUMN tenants.max_products IS 'Maximum number of products allowed';
COMMENT ON COLUMN tenants.max_customers IS 'Maximum number of customers allowed';
COMMENT ON COLUMN tenants.max_invoices_per_month IS 'Maximum invoices per month';
COMMENT ON COLUMN tenants.advanced_reporting IS 'Whether advanced reporting is enabled';
COMMENT ON COLUMN tenants.api_access IS 'Whether API access is enabled';
COMMENT ON COLUMN tenants.priority_support IS 'Whether priority support is enabled';