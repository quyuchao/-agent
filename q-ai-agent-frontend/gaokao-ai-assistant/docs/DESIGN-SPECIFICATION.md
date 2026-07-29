# 高考志愿AI助手 - 设计规范文档

> 本文档定义了高考志愿AI助手前端应用的完整设计规范，包括色彩系统、字体系统、间距系统、圆角规范、阴影系统等。所有开发人员必须遵循此规范。

---

## 📌 设计理念

**科技未来风** - 现代、科技感、年轻化
- 采用玻璃拟态设计
- 渐变色主色调
- 流畅的动画过渡
- 清晰的信息层级

---

## 🎨 色彩系统

### 主题色
| 用途 | 颜色值 | 说明 |
|------|--------|------|
| 主色-起点 | `#1890FF` | 科技蓝 |
| 主色-终点 | `#36D1DC` | 天青蓝 |
| 主色-渐变 | `linear-gradient(135deg, #1890FF 0%, #36D1DC 100%)` | 主色渐变 |
| 主色-强调 | `#0052D9` | 深蓝 |
| 主色-浅色 | `#E6F4FF` | 浅蓝背景 |

### 功能色
| 用途 | 颜色值 | 说明 |
|------|--------|------|
| 成功 | `#52C41A` | 绿色 |
| 警告 | `#FAAD14` | 橙色 |
| 错误 | `#FF4D4F` | 红色 |
| 信息 | `#1890FF` | 蓝色 |

### 中性色
| 用途 | 颜色值 | 说明 |
|------|--------|------|
| 标题 | `#1D2129` | 主要文字 |
| 正文 | `#4E5969` | 正文文字 |
| 辅助 | `#86909C` | 次要文字 |
| 占位 | `#C9CDD4` | 占位文字 |
| 分割线 | `#E5E6EB` | 分割线 |
| 背景 | `#F7F8FA` | 页面背景 |
| 卡片背景 | `#FFFFFF` | 卡片背景 |

### 特殊功能色
| 用途 | 颜色值 | 说明 |
|------|--------|------|
| Agent紫色 | `#722ED1` | Agent智能体 |
| Agent渐变 | `linear-gradient(135deg, #722ED1 0%, #B37FEB 100%)` | Agent渐变 |
| 冲刺-红 | `#FF4D4F` | 高风险/冲刺 |
| 稳妥-绿 | `#52C41A` | 中等/稳妥 |
| 保底-蓝 | `#1890FF` | 低风险/保底 |

---

## 📝 字体系统

### 字体家族
```css
font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
```

### 字号层级
| 层级 | 字号 | 字重 | 行高 | 使用场景 |
|------|------|------|------|---------|
| XXL | 48rpx | 700 | 1.4 | 大标题（页面主标题） |
| XL | 40rpx | 600 | 1.4 | 页面标题 |
| L | 32rpx | 600 | 1.5 | 卡片标题、模块标题 |
| M | 28rpx | 500 | 1.5 | 正文、列表项 |
| S | 24rpx | 400 | 1.6 | 辅助文字、标签 |
| XS | 20rpx | 400 | 1.6 | 小字、说明文字 |

### 字重使用规范
- **700** - 页面主标题、关键数据
- **600** - 卡片标题、模块标题
- **500** - 正文内容
- **400** - 辅助说明文字

---

## 📐 间距系统

### 基础单位
**8rpx** - 所有间距基于8rpx的倍数

### 间距规范
| 类别 | 尺寸 | 使用场景 |
|------|------|---------|
| xs | 4rpx | 细微调整、图标间距 |
| sm | 8rpx | 标签内边距、紧凑布局 |
| md | 12rpx | 小组件间距 |
| base | 16rpx | 元素间距 |
| lg | 24rpx | 卡片内边距 |
| xl | 32rpx | 区块间距 |
| 2xl | 48rpx | 页面边距、区域间距 |

---

## 🔲 圆角规范

| 类别 | 尺寸 | 使用场景 |
|------|------|---------|
| none | 0 | 无圆角（分割线等） |
| sm | 8rpx | 标签、小按钮 |
| base | 12rpx | 输入框、小卡片 |
| md | 16rpx | 卡片、弹窗 |
| lg | 20rpx | 大卡片、Banner |
| xl | 24rpx | 主按钮、大区块 |
| full | 50% | 圆形按钮、头像 |

### 按钮圆角
- **主按钮**：44rpx（44rpx高度的一半）
- **次按钮**：8rpx
- **图标按钮**：50%（圆形）

---

## 💫 阴影系统

| 层级 | 阴影值 | 使用场景 |
|------|--------|---------|
| sm | `0 2rpx 8rpx rgba(0, 0, 0, 0.04)` | 小元素、按钮悬浮 |
| base | `0 4rpx 12rpx rgba(0, 0, 0, 0.05)` | 卡片悬浮 |
| md | `0 8rpx 24rpx rgba(0, 0, 0, 0.08)` | 弹窗、浮层 |
| lg | `0 12rpx 32rpx rgba(0, 0, 0, 0.12)` | Modal对话框 |

### 主色阴影
```css
/* 主色发光 */
box-shadow: 0 0 20rpx rgba(24, 144, 255, 0.3);

/* 主色渐变阴影 */
box-shadow: 0 8rpx 24rpx rgba(24, 144, 255, 0.3);
```

---

## 🎭 动画规范

### 入场动画
| 动画名称 | 效果 | 时长 | 缓动函数 |
|---------|------|------|---------|
| fadeIn | 淡入 | 0.3s | ease-out |
| slideUp | 向上滑入 | 0.4s | cubic-bezier(0.4, 0, 0.2, 1) |
| slideDown | 向下滑入 | 0.4s | cubic-bezier(0.4, 0, 0.2, 1) |
| scaleIn | 缩放进入 | 0.3s | cubic-bezier(0.34, 1.56, 0.64, 1) |

### 交互动画
| 效果 | 时长 | 缓动函数 |
|------|------|---------|
| 按钮按压 | 0.15s | ease-out |
| 卡片悬浮 | 0.3s | cubic-bezier(0.4, 0, 0.2, 1) |
| 页面切换 | 0.3s | ease-in-out |

### CSS类名规范
```css
.fade-enter-active { animation: fadeIn 0.3s ease-out; }
.fade-leave-active { animation: fadeIn 0.3s ease-out reverse; }
```

---

## 📦 组件规范

### 按钮组件
#### 主按钮
```css
.btn-primary {
  height: 88rpx;
  background: linear-gradient(135deg, #1890FF 0%, #36D1DC 100%);
  color: #ffffff;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 44rpx;
  box-shadow: 0 8rpx 24rpx rgba(24, 144, 255, 0.3);
}
```

#### 次按钮
```css
.btn-secondary {
  height: 88rpx;
  background: #ffffff;
  color: #1890FF;
  font-size: 32rpx;
  font-weight: 500;
  border-radius: 8rpx;
  border: 2rpx solid #1890FF;
}
```

#### 文字按钮
```css
.btn-text {
  height: auto;
  background: transparent;
  color: #1890FF;
  font-size: 28rpx;
  padding: 0;
}
```

### 输入框组件
```css
.input-field {
  height: 88rpx;
  background: #F7F8FA;
  border: 1rpx solid transparent;
  border-radius: 12rpx;
  padding: 0 32rpx;
  font-size: 28rpx;
  color: #1D2129;
}

.input-field:focus {
  border-color: #1890FF;
  box-shadow: 0 0 0 6rpx rgba(24, 144, 255, 0.1);
}
```

### 卡片组件
```css
.card {
  background: #ffffff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}
```

### 标签组件
```css
.tag {
  display: inline-block;
  padding: 8rpx 16rpx;
  background: rgba(24, 144, 255, 0.1);
  color: #1890FF;
  font-size: 22rpx;
  border-radius: 8rpx;
}
```

---

## 📱 页面布局规范

### 页面结构
```
┌─────────────────────────────────┐
│ 顶部导航栏 (88rpx + 安全区域)   │
├─────────────────────────────────┤
│                                 │
│         页面内容区域              │
│         (flex: 1)               │
│                                 │
├─────────────────────────────────┤
│ 底部TabBar (100rpx + 安全区域)  │
└─────────────────────────────────┘
```

### 安全区域
```css
padding-bottom: constant(safe-area-inset-bottom);
padding-bottom: env(safe-area-inset-bottom);
```

### 页面内边距
```css
padding: 30rpx;  /* 标准页面边距 */
margin: 0 30rpx; /* 左右边距的区块 */
```

---

## 🎨 图标规范

### 尺寸
| 类别 | 尺寸 | 使用场景 |
|------|------|---------|
| xs | 32rpx | 小图标 |
| sm | 40rpx | 列表图标 |
| base | 48rpx | TabBar图标 |
| lg | 56rpx | 功能图标 |
| xl | 64rpx | 大图标 |

### 颜色
- TabBar正常状态：`#86909C`
- TabBar选中状态：`#1890FF`
- 功能图标：`#333333`（深色）或 `#666666`（浅色）

---

## 📊 数据展示规范

### 统计数字
- 数字字号：36-48rpx
- 数字字重：700
- 数字颜色：主题色或深色

### 进度条
- 高度：12rpx
- 圆角：6rpx
- 背景色：`#F0F0F0`
- 填充色：渐变色

### 概率显示
| 概率范围 | 颜色 | 含义 |
|---------|------|------|
| 90-100% | `#52C41A` | 非常稳妥 |
| 60-89% | `#52C41A` | 稳妥 |
| 40-59% | `#FAAD14` | 中等 |
| 20-39% | `#FF4D4F` | 冲刺 |
| 0-19% | `#FF4D4F` | 较高风险 |

---

## ✅ 代码规范

### Class命名
- 使用小写字母和连字符
- 组件级样式使用BEM命名法
- 示例：`card__title`、`button--primary`

### 样式顺序
1. 定位（position, top, left）
2. 盒模型（width, height, margin, padding）
3. 视觉（background, border, shadow）
4. 文字（font-size, font-weight, color）
5. 其他（animation, transition）

### 颜色使用
- 优先使用CSS变量
- 示例：`color: var(--primary-color);`
- 避免硬编码颜色值

---

## 🔧 SCSS规范

### 变量定义
```scss
// colors.scss
$primary-color: #1890FF;
$success-color: #52C41A;
$error-color: #FF4D4F;

// typography.scss
$font-size-xxl: 48rpx;
$font-size-xl: 40rpx;

// spacing.scss
$spacing-base: 8rpx;
$spacing-lg: 24rpx;
$spacing-xl: 32rpx;
```

### Mixins
```scss
@mixin flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

@mixin card {
  background: #ffffff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}
```

---

## 📝 文案规范

### 按钮文案
- 动作型："提交"、"确认"、"取消"、"保存"
- 导向型："查看详情"、"了解更多"、"开始使用"
- 禁止："好"、"是"、"确定"（过于简单）

### 提示文案
- 成功提示：绿色背景 + 白色文字
- 警告提示：橙色背景 + 白色文字
- 错误提示：红色背景 + 白色文字
- 常规提示：灰色背景 + 深色文字

---

## 📂 文件结构

```
src/
├── styles/
│   ├── variables.scss      # 设计变量
│   ├── common.scss         # 通用样式
│   ├── animations.scss     # 动画
│   └── mixins.scss         # Mixins
├── components/
│   └── ...
└── pages/
    └── ...
```

---

## 🚀 实施指南

### 新页面开发
1. 引用全局样式文件
2. 使用设计变量而非硬编码
3. 遵循字号和间距规范
4. 添加适当的动画效果

### 样式审查清单
- [ ] 是否使用了设计变量？
- [ ] 字号是否符合规范？
- [ ] 间距是否符合8rpx倍数？
- [ ] 圆角是否规范？
- [ ] 是否添加了适当的动画？
- [ ] 是否有视觉一致性？

---

## 📞 联系方式

如有问题，请联系：
- UI设计师：[设计师姓名]
- 前端开发组：[开发组邮箱]

---

**文档版本**: v1.0  
**最后更新**: 2024-05-13  
**维护团队**: 高考志愿AI助手开发组
