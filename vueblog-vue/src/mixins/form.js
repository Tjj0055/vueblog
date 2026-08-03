// el-form 的提交/重置逻辑，组件只需实现 onSubmit
export default {
  methods: {
    submitForm(formName) {
      this.$refs[formName].validate((valid) => {
        if (!valid) {
          console.log('error submit!!')
          return false
        }
        this.onSubmit()
      })
    },
    resetForm(formName) {
      this.$refs[formName].resetFields()
    }
  }
}
