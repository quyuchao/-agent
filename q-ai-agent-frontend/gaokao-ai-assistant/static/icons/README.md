# 图标库使用说明

## 概述

本项目使用 **Remix Icon** 风格的 SVG 图标，通过 `IconSvg` 组件统一管理和使用。

## 组件说明

### IconSvg 组件

位置: `@/components/IconSvg.vue`

### 使用方式

```vue
<template>
  <IconSvg name="home" :size="24" color="#1677FF" />
</template>

<script setup lang="ts">
import IconSvg from '@/components/IconSvg.vue'
</script>
```

### Props

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| name | string | - | 图标名称（必填） |
| size | number | 24 | 图标大小，单位 rpx |
| color | string | currentColor | 图标颜色 |

## 可用图标列表

### 导航类
| 图标名 | 说明 |
|--------|------|
| home | 首页 |
| school | 院校 |
| book | 书本/专业 |
| discover | 发现 |
| user | 用户/我的 |

### 功能类
| 图标名 | 说明 |
|--------|------|
| search | 搜索 |
| microphone | 麦克风/语音 |
| chart | 图表/统计 |
| robot | 机器人/AI |
| heart | 心形/收藏 |
| star | 星形 |
| settings | 设置 |

### 箭头类
| 图标名 | 说明 |
|--------|------|
| arrowRight | 右箭头 |

## 添加新图标

在 `IconSvg.vue` 组件的 `icons` 对象中添加新图标：

```typescript
const icons: Record<string, string> = {
  // 现有图标...
  'newIcon': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
    <!-- SVG路径 -->
  </svg>`
}
```

## 图标来源

- Remix Icon: https://remixicon.com/
- Iconfont: https://www.iconfont.cn/
