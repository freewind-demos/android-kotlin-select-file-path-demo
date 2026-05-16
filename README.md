# android-kotlin-select-file-path-demo

## 做什么

点 `Selector` 选一个文件。

然后页面显示：

1. 文件名
2. app cache 内副本的绝对路径
3. 原始 `content://` `Uri`

## 关键问题

这个 demo 不能稳定拿到“用户所选文件在系统里的原始物理绝对路径”。

根因：

1. Android 新版文件选择通常走 SAF `Storage Access Framework`
2. `OpenDocument` 返回的常见是 `content://...`，不是裸文件路径
3. 很多 provider 根本不暴露真实磁盘路径
4. 就算某些机型/某些 provider 能查到路径，也不通用，不可作为 demo 正确语义

所以这里展示的“绝对路径”不是原文件物理路径，而是：

1. 先把选中的内容复制到 app 自己的 cache 目录
2. 再显示这个 cache 文件的绝对路径

这样做的好处：

1. 路径稳定
2. 可直接访问
3. 不依赖 provider 私有实现
4. demo 语义清楚，不误导

## 当前实现

选择完成后：

1. `SystemApi` 打开文件选择器
2. `Handler` 收到 `Uri`
3. `PersistenceApi` 读取 `Uri` 内容并复制到 `cacheDir`
4. `Store` 更新 UI

## 结论

若需求是“选文件后拿内容并继续处理”，当前做法是对的。

若需求是“必须拿原始物理绝对路径”，那通常不是代码没写完，而是 Android 平台语义本身就不保证这件事。
