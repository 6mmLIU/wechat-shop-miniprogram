const DEFAULT_PRODUCT_IMAGE = "/assets/products/product-placeholder.png";
const DEFAULT_BANNER_IMAGE = "/assets/banners/hero-digital.png";

const PRODUCT_MAIN_IMAGES = {
  1: "/assets/products/aurora-x1-main.png",
  2: "/assets/products/nexbook-air-14-main.png",
  3: "/assets/products/stride-pro-main.png",
  4: "/assets/products/modular-storage-main.png",
  5: "/assets/products/headphones.png",
  6: "/assets/products/bottle.png"
};

const LEGACY_PRODUCT_IMAGES = {
  "/assets/products/phone.png": PRODUCT_MAIN_IMAGES[1],
  "/assets/products/laptop.png": PRODUCT_MAIN_IMAGES[2],
  "/assets/products/shoe.png": PRODUCT_MAIN_IMAGES[3],
  "/assets/products/organizer.png": PRODUCT_MAIN_IMAGES[4]
};

function resolveProductImage(imageUrl, productId) {
  if (imageUrl && LEGACY_PRODUCT_IMAGES[imageUrl]) {
    return LEGACY_PRODUCT_IMAGES[imageUrl];
  }
  return imageUrl || PRODUCT_MAIN_IMAGES[productId] || DEFAULT_PRODUCT_IMAGE;
}

function resolveBannerImage(imageUrl) {
  return imageUrl || DEFAULT_BANNER_IMAGE;
}

module.exports = {
  DEFAULT_BANNER_IMAGE,
  DEFAULT_PRODUCT_IMAGE,
  resolveBannerImage,
  resolveProductImage
};
