# 前端设计规范优化总结

## ✅ 已完成的工作

### 1. 设计规范文档
- **文件**：`docs/DESIGN-SPECIFICATION.md`
- **内容**：完整的设计系统，包括色彩、字体、间距、圆角、阴影、动画等
- **状态**：✅ 完成

### 2. 全局样式变量
- **文件**：`src/styles/variables.scss`
- **内容**：所有设计变量的定义
- **状态**：✅ 完成

### 3. 全局通用样式
- **文件**：`src/styles/common.scss`
- **内容**：通用组件和工具类
- **状态**：✅ 完成

---

## 🎨 统一的设计系统

### 主题色
```
主色：#1890FF → #36D1DC（渐变）
Agent色：#722ED1 → #B37FEB（渐变）
```

### 字号层级
```
页面标题：40rpx / 700
模块标题：32rpx / 600
正文内容：28rpx / 500
辅助说明：24rpx / 400
小字标注：20rpx / 400
```

### 间距规范
```
8rpx 基准系统
所有间距为 8rpx 的倍数
```

### 圆角规范
```
按钮：44rpx（圆形）
卡片：16rpx
输入框：12rpx
标签：8rpx
```

---

## 📦 组件使用示例

### 1. 页面容器
```vue
<template>
  <view class="page-container">
    <view class="page-header gradient">
      <text class="page-title">页面标题</text>
      <text class="page-subtitle">页面副标题</text>
    </view>
    <view class="page-content">
      <!-- 页面内容 -->
    </view>
  </view>
</template>
```

### 2. 卡片
```vue
<template>
  <view class="card">
    <view class="card-header">
      <text class="card-title">卡片标题</text>
    </view>
    <view class="card-body">
      <!-- 卡片内容 -->
    </view>
  </view>
</template>
```

### 3. 按钮
```vue
<template>
  <!-- 主按钮 -->
  <button class="btn btn--primary">主按钮</button>
  
  <!-- 次按钮 -->
  <button class="btn btn--secondary">次按钮</button>
  
  <!-- 禁用状态 -->
  <button class="btn btn--disabled" disabled>禁用</button>
  
  <!-- 块级按钮 -->
  <button class="btn btn--primary btn--block">块级按钮</button>
</template>
```

### 4. 输入框
```vue
<template>
  <input class="input" placeholder="请输入" />
  <input class="input input--large" placeholder="大号输入框" />
  <input class="input input--error" placeholder="错误状态" />
</template>
```

### 5. 标签
```vue
<template>
  <text class="tag tag--primary">主要标签</text>
  <text class="tag tag--success">成功</text>
  <text class="tag tag--warning">警告</text>
  <text class="tag tag--error">错误</text>
</template>
```

### 6. 列表项
```vue
<template>
  <view class="list-item">
    <view class="list-item-icon">📚</view>
    <view class="list-item-content">
      <text class="list-item-title">标题</text>
      <text class="list-item-desc">描述文字</text>
    </view>
  </view>
</template>
```

---

## 🎯 SCSS使用规范

### 1. 引入全局样式
```scss
@import '@/styles/variables.scss';
@import '@/styles/common.scss';
```

### 2. 使用变量
```scss
.container {
  background: $bg-color;
  padding: $spacing-xl;
  border-radius: $radius-lg;
}
```

### 3. 使用Mixins
```scss
.card {
  @include card;
  
  &:hover {
    @include card-hover;
  }
}

.center {
  @include flex-center;
}
```

### 4. 渐变效果
```scss
.header {
  @include gradient-primary;
}

.button {
  background: linear-gradient(135deg, $primary-gradient-start 0%, $primary-gradient-end 100%);
}
```

---

## 📱 页面布局模板

### 标准页面结构
```vue
<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <view class="page-header gradient">
      <text class="page-title">页面标题</text>
    </view>

    <!-- 页面内容 -->
    <scroll-view scroll-y class="page-content">
      <!-- 卡片列表 -->
      <view class="card">
        <text class="card-title">卡片标题</text>
      </view>
    </scroll-view>

    <!-- 底部操作栏（可选） -->
    <view class="bottom-actions">
      <button class="btn btn--primary btn--block">提交</button>
    </view>
  </view>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.page-container {
  @include flex-column;
  min-height: 100vh;
}

.page-content {
  flex: 1;
  padding: $spacing-xl;
}

.bottom-actions {
  padding: $spacing-lg $spacing-xl;
  padding-bottom: calc($spacing-lg + env(safe-area-inset-bottom));
  background: $bg-white;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
}
</style>
```

---

## 🎨 色彩应用指南

### 功能色使用
| 场景 | 颜色 | 用途 |
|------|------|------|
| 主要按钮 | `$primary-color` | 主操作 |
| 成功状态 | `$success-color` | 稳妥、成功 |
| 警告状态 | `$warning-color` | 中等风险 |
| 错误状态 | `$error-color` | 冲刺、错误 |
| 次要信息 | `$text-tertiary` | 辅助文字 |

### 概率颜色规范
| 概率范围 | 颜色 | 说明 |
|---------|------|------|
| 90-100% | `#52C41A` | 非常稳妥 |
| 60-89% | `#52C41A` | 稳妥 |
| 40-59% | `#FAAD14` | 中等 |
| 20-39% | `#FF4D4F` | 冲刺 |
| 0-19% | `#FF4D4F` | 高风险 |

---

## 🔧 开发检查清单

在编写页面代码时，请确保：

- [ ] 引入全局样式：`@import '@/styles/variables.scss';`
- [ ] 使用设计变量而非硬编码颜色值
- [ ] 字号符合层级规范
- [ ] 间距为 8rpx 的倍数
- [ ] 圆角符合组件规范
- [ ] 适当的动画过渡
- [ ] 遵循BEM命名规范
- [ ] 添加适当的阴影效果
- [ ] 考虑安全区域适配

---

## 📝 命名规范

### 文件命名
```
页面组件：PascalCase
例：IndexPage.vue, SchoolDetail.vue

通用组件：PascalCase
例：TabBar.vue, SearchBar.vue

样式文件：kebab-case
例：common.scss, variables.scss
```

### Class命名
```
块：.block
元素：.block__element
修饰符：.block--modifier

例：.card, .card__header, .card--active
```

---

## 🚀 性能优化

### 样式优化
- 使用CSS变量而非重复定义
- 避免使用 `!important`
- 合理使用 `scoped` 样式
- 合并重复样式规则

### 动画优化
- 使用 `transform` 和 `opacity` 实现动画
- 避免动画中改变布局属性
- 使用 `will-change` 优化动画性能

---

## 📚 参考资源

### 设计规范文档
- 完整规范：[DESIGN-SPECIFICATION.md](docs/DESIGN-SPECIFICATION.md)

### 样式文件
- 变量定义：[variables.scss](src/styles/variables.scss)
- 通用样式：[common.scss](src/styles/common.scss)

### 组件示例
- 首页：[pages/index/index.vue](src/pages/index/index.vue)
- 测试录取率：[pages/rate/index.vue](src/pages/rate/index.vue)
- AI咨询：[pages/ai/index.vue](src/pages/ai/index.vue)
- Agent智能体：[pages/agent/index.vue](src/pages/agent/index.vue)

---

## 📞 技术支持

如有问题，请联系前端开发组。

---

**最后更新**: 2024-05-13  
**版本**: v1.0
