<template>
  <div class="upload-container">
    <h2>上传图书封面</h2>
    <el-upload
      action="http://localhost:8080/file/upload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :before-upload="beforeUpload"
      :file-list="fileList">
      <el-button type="primary">点击上传</el-button>
      <div slot="tip" class="el-upload__tip">
        【前端校验】只能上传 jpg/png 图片（但可以用 Burp 绕过）
      </div>
    </el-upload>

    <div v-if="imageUrl" style="margin-top: 20px;">
      <h3>上传成功，访问地址：</h3>
      <p>{{ imageUrl }}</p>
      <el-image :src="'http://localhost:8080' + imageUrl" style="width: 300px; height: 300px;"></el-image>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UploadView',
  data() {
    return {
      fileList: [],
      imageUrl: ''
    }
  },
  methods: {
    // 前端校验（只能拦老实人，Burp 抓包可绕过）
    beforeUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('只能上传 JPG/PNG 图片!')
        return false
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB!')
        return false
      }
      return true
    },
    // 上传成功回调
    handleSuccess(res) {
      if (res.code === '200') {
        this.imageUrl = res.data   // 存后端返回的路径，用于显示图片
        this.$message.success('上传成功')
      } else {
        this.$message.error(res.msg || '上传失败')
      }
    },
    // 上传失败回调
    handleError(err) {
      this.$message.error('上传失败，请检查网络')
      console.error(err)
    }
  }
}
</script>

<style scoped>
.upload-container {
  padding: 20px;
}
h2 {
  margin-bottom: 20px;
}
</style>