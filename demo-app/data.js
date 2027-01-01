'use strict';

// Prices are in cents to avoid floating-point rounding.
const PRODUCTS = [
  { id: 'p-100', name: 'Oak Desk Lamp', category: 'home', price: 4999, stock: 12 },
  { id: 'p-101', name: 'Linen Throw Blanket', category: 'home', price: 3450, stock: 20 },
  { id: 'p-102', name: 'Ceramic Pour-Over Set', category: 'kitchen', price: 2899, stock: 15 },
  { id: 'p-103', name: 'Cast Iron Skillet', category: 'kitchen', price: 3999, stock: 8 },
  { id: 'p-104', name: 'Bamboo Cutting Board', category: 'kitchen', price: 1899, stock: 30 },
  { id: 'p-105', name: 'Wool Hiking Socks', category: 'outdoor', price: 1599, stock: 40 },
  { id: 'p-106', name: 'Insulated Water Bottle', category: 'outdoor', price: 2499, stock: 25 },
  { id: 'p-107', name: 'Trail Headlamp', category: 'outdoor', price: 3299, stock: 3 },
];

const SEED_USERS = [
  { email: 'shopper@lumen.test', password: 'Passw0rd!', name: 'Sam Shopper', locked: false },
  { email: 'locked@lumen.test', password: 'Passw0rd!', name: 'Lee Locked', locked: true },
];

module.exports = { PRODUCTS, SEED_USERS };
