<template>
  <footer class="app-footer">
    <div class="footer-inner">
      <div class="footer-top">
        <!-- Brand -->
        <div class="footer-brand">
          <div class="footer-logo">
            <el-icon :size="24"><Opportunity /></el-icon>
            <span class="footer-logo-text">PetPlanet</span>
          </div>
          <p class="footer-desc">
            您身边的一站式宠物服务平台，让每一只宠物都被温柔以待。
          </p>
        </div>

        <!-- Links -->
        <div class="footer-links">
          <div class="footer-link-group">
            <h4>关于我们</h4>
            <a href="javascript:void(0)">平台介绍</a>
            <a href="javascript:void(0)">团队成员</a>
            <a href="javascript:void(0)">发展历程</a>
          </div>
          <div class="footer-link-group">
            <h4>联系方式</h4>
            <a href="javascript:void(0)">在线客服</a>
            <a href="javascript:void(0)">意见反馈</a>
            <a href="javascript:void(0)">商务合作</a>
          </div>
          <div class="footer-link-group">
            <h4>法律条款</h4>
            <a href="javascript:void(0)">服务协议</a>
            <a href="javascript:void(0)">隐私政策</a>
            <a href="javascript:void(0)">免责声明</a>
          </div>
        </div>
      </div>

      <div class="footer-divider"></div>

      <!-- Copyright -->
      <div class="footer-bottom">
        <p class="copyright">
          &copy; {{ currentYear }} PetPlanet 宠物星球. All rights reserved.
        </p>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue'
import { Opportunity } from '@element-plus/icons-vue'

const currentYear = computed(() => new Date().getFullYear())
</script>

<style scoped>
.app-footer {
  background: #1a1a2e;
  color: rgba(255, 255, 255, 0.7);
  padding: 48px 0 24px;
  margin-top: auto;
}

.footer-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 32px;
}

.footer-top {
  display: flex;
  justify-content: space-between;
  gap: 60px;
}

/* Brand */
.footer-brand {
  max-width: 320px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
  margin-bottom: 16px;
}

.footer-logo-text {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.footer-desc {
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.5);
}

/* Links */
.footer-links {
  display: flex;
  gap: 60px;
}

.footer-link-group h4 {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 16px;
}

.footer-link-group a {
  display: block;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  text-decoration: none;
  margin-bottom: 10px;
  transition: all 0.3s ease;
}

.footer-link-group a:hover {
  color: #667eea;
  transform: translateX(4px);
}

/* Divider */
.footer-divider {
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255, 255, 255, 0.1),
    transparent
  );
  margin: 32px 0 20px;
}

/* Copyright */
.footer-bottom {
  text-align: center;
}

.copyright {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.35);
}

/* Responsive */
@media (max-width: 768px) {
  .footer-top {
    flex-direction: column;
    gap: 32px;
  }

  .footer-links {
    gap: 32px;
    flex-wrap: wrap;
  }

  .footer-brand {
    max-width: 100%;
  }
}
</style>
