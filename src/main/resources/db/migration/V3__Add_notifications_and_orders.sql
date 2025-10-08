-- Create notifications table
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(50),
    subject VARCHAR(500),
    message TEXT,
    template_data TEXT,
    reference_id BIGINT,
    reference_type VARCHAR(50),
    tenant_id BIGINT REFERENCES tenants(id),
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at TIMESTAMP,
    error_message TEXT,
    retry_count INTEGER DEFAULT 0,
    next_retry_at TIMESTAMP
);

-- Create email_templates table
CREATE TABLE email_templates (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    subject VARCHAR(500),
    html_content TEXT,
    text_content TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    tenant_id BIGINT REFERENCES tenants(id),
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    available_variables TEXT
);

-- Create orders table
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(255) UNIQUE NOT NULL,
    customer_id BIGINT REFERENCES customers(id),
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(19,2),
    notes TEXT,
    requested_by BIGINT REFERENCES users(id),
    approved_by BIGINT REFERENCES users(id),
    approval_notes TEXT,
    approved_at TIMESTAMP,
    rejected_by BIGINT REFERENCES users(id),
    rejection_reason TEXT,
    rejected_at TIMESTAMP,
    tenant_id BIGINT REFERENCES tenants(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create order_items table
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    product_id BIGINT REFERENCES products(id),
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(19,2) NOT NULL,
    total_price DECIMAL(19,2) NOT NULL,
    notes TEXT
);

-- Create indexes for better performance
CREATE INDEX idx_notifications_tenant_id ON notifications(tenant_id);
CREATE INDEX idx_notifications_status ON notifications(status);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
CREATE INDEX idx_email_templates_tenant_id ON email_templates(tenant_id);
CREATE INDEX idx_email_templates_type ON email_templates(type);
CREATE INDEX idx_orders_tenant_id ON orders(tenant_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);

-- Insert default email templates
INSERT INTO email_templates (type, name, subject, html_content, text_content, active, available_variables) VALUES
('LOW_STOCK_ALERT', 'Alerte Stock Bas', 'Alerte : Stock faible pour {productName}',
 '<html><body>
 <h2>Alerte Stock Bas</h2>
 <p>Le produit <strong>{productName}</strong> a un stock faible.</p>
 <p>Quantité actuelle : <strong>{currentQuantity}</strong></p>
 <p>Seuil minimum : <strong>{minThreshold}</strong></p>
 <p>Veuillez réapprovisionner rapidement.</p>
 <br>
 <p>Cordialement,<br>Votre équipe PME Manager</p>
 </body></html>',
 'Alerte Stock Bas

Le produit {productName} a un stock faible.
Quantité actuelle : {currentQuantity}
Seuil minimum : {minThreshold}

Veuillez réapprovisionner rapidement.

Cordialement,
Votre équipe PME Manager',
 true, '["productName", "currentQuantity", "minThreshold"]'),

('OVERDUE_INVOICE_ALERT', 'Facture en Retard', 'Rappel : Facture {invoiceNumber} en retard',
 '<html><body>
 <h2>Rappel de Facture</h2>
 <p>Cher client,</p>
 <p>La facture <strong>{invoiceNumber}</strong> d''un montant de <strong>{amount}€</strong> est en retard de paiement.</p>
 <p>Date d''échéance : <strong>{dueDate}</strong></p>
 <p>Nous vous prions de régulariser cette situation dans les plus brefs délais.</p>
 <br>
 <p>Cordialement,<br>{companyName}</p>
 </body></html>',
 'Rappel de Facture

Cher client,

La facture {invoiceNumber} d''un montant de {amount}€ est en retard de paiement.
Date d''échéance : {dueDate}

Nous vous prions de régulariser cette situation dans les plus brefs délais.

Cordialement,
{companyName}',
 true, '["invoiceNumber", "amount", "dueDate", "companyName"]'),

('ORDER_APPROVAL_REQUEST', 'Demande d''Approbation Commande', 'Nouvelle commande à approuver : {orderNumber}',
 '<html><body>
 <h2>Demande d''Approbation de Commande</h2>
 <p>Une nouvelle commande nécessite votre approbation.</p>
 <p><strong>Numéro de commande :</strong> {orderNumber}</p>
 <p><strong>Client :</strong> {customerName}</p>
 <p><strong>Montant total :</strong> {totalAmount}€</p>
 <p><strong>Demandé par :</strong> {requestedBy}</p>
 <br>
 <p><a href="{approvalUrl}">Approuver la commande</a></p>
 <br>
 <p>Cordialement,<br>Système PME Manager</p>
 </body></html>',
 'Demande d''Approbation de Commande

Une nouvelle commande nécessite votre approbation.

Numéro de commande : {orderNumber}
Client : {customerName}
Montant total : {totalAmount}€
Demandé par : {requestedBy}

Cordialement,
Système PME Manager',
 true, '["orderNumber", "customerName", "totalAmount", "requestedBy", "approvalUrl"]');

-- Add comments for documentation
COMMENT ON TABLE notifications IS 'Table des notifications système (emails, SMS, etc.)';
COMMENT ON TABLE email_templates IS 'Templates d''emails personnalisables';
COMMENT ON TABLE orders IS 'Commandes clients avec workflow d''approbation';
COMMENT ON TABLE order_items IS 'Lignes de commandes';