<script>
import { useUserStore } from './store/user'

export default {
  onLaunch() {
    const store = useUserStore()
    if (!store.token) {
      uni.reLaunch({ url: '/pages/login/index' })
    }
  },
}
</script>

<style lang="scss">
@import './uni.scss';

page {
  background: $bg-page;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'PingFang SC',
    'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  font-size: 28rpx;
  color: $text-regular;
  -webkit-font-smoothing: antialiased;
  line-height: 1.6;
}

/* ===== Common Classes */
.page-container {
  padding: 28rpx;
  min-height: 100vh;
  box-sizing: border-box;
}

.page-header {
  @include flex-between;
  margin-bottom: 28rpx;
  padding: 0 4rpx;
}

.page-title {
  font-size: 42rpx;
  font-weight: 800;
  color: $text-primary;
  letter-spacing: -1rpx;
}

.card {
  @include card-base;
  margin-bottom: 20rpx;
}

.gradient-header {
  @include gradient-primary;
  padding: 88rpx 40rpx 52rpx;
  color: #fff;
  border-radius: 0 0 $radius-xl $radius-xl;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    top: -60rpx;
    right: -60rpx;
    width: 240rpx;
    height: 240rpx;
    border-radius: 50%;
    background: rgba(201, 162, 39, 0.08);
  }
}

.btn-primary {
  background: linear-gradient(135deg, $accent-dark, $accent, $accent-light);
  color: #fff;
  border: none;
  border-radius: $radius-full;
  font-weight: 700;
  font-size: 28rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  box-shadow: $shadow-gold;
  transition: all 0.2s;
  letter-spacing: 2rpx;

  &:active {
    transform: scale(0.97);
    opacity: 0.9;
  }

  &[disabled] {
    opacity: 0.4;
    box-shadow: none;
  }
}

.btn-outline {
  background: transparent;
  color: $text-secondary;
  border: 2rpx solid $border;
  border-radius: $radius-full;
  font-weight: 600;
  font-size: 28rpx;
  height: 88rpx;
  line-height: 84rpx;
  text-align: center;

  &:active {
    background: $bg-page;
  }
}

.tag {
  display: inline-flex;
  align-items: center;
  padding: 4rpx 20rpx;
  border-radius: $radius-full;
  font-size: 22rpx;
  font-weight: 600;
  height: 44rpx;
  letter-spacing: 1rpx;

  &-primary { background: rgba(26, 26, 46, 0.08); color: $primary; }
  &-success { background: $success-light; color: $success; }
  &-warning { background: $warning-light; color: $accent-dark; }
  &-danger { background: $danger-light; color: $danger; }
  &-info { background: $info-light; color: $info; }
}

.empty-state {
  @include flex-center;
  flex-direction: column;
  padding: 120rpx 0;
  color: $text-placeholder;

  .empty-icon { font-size: 100rpx; margin-bottom: 24rpx; opacity: 0.35; }
  .empty-text { font-size: 28rpx; letter-spacing: 1rpx; }
}

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $text-secondary;
  margin-bottom: 20rpx;
  letter-spacing: 2rpx;
}

.loading-more {
  text-align: center;
  padding: 32rpx;
  color: $text-placeholder;
  font-size: 24rpx;
  letter-spacing: 1rpx;
}

.safe-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
