<template>
  <div class="footer-wrapper">
    <div class="footer-content">
      <div class="footer-brand">
        <img src="@/assets/imgs/logo.png" alt="" class="footer-logo">
        <div class="brand-text">
          <span class="brand-name">校园小卖部</span>
          <span class="brand-sub">便捷生活，从这里开始</span>
        </div>
      </div>
      <div class="footer-info">
        <span>© 2026 校园小卖部 All Rights Reserved</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.footer-wrapper {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin-top: auto;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.footer-logo {
  width: 36px;
  height: 36px;
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-name {
  color: white;
  font-size: 18px;
  font-weight: bold;
  letter-spacing: 2px;
}

.brand-sub {
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  margin-top: 2px;
}

.footer-info {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}
</style>