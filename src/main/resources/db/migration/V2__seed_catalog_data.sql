INSERT INTO merchants (id, name, active)
VALUES ('11111111-1111-1111-1111-111111111111', 'Demo Merchant', true)
ON CONFLICT (id) DO NOTHING;

INSERT INTO payment_methods (id, merchant_id, type, masked_pan, brand, active)
VALUES ('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'CARD', '411111******1111', 'VISA', true)
ON CONFLICT (id) DO NOTHING;
