<script>
export default {
  name: 'MenuItem',
  functional: true,
  props: {
    icon: {
      type: String,
      default: ''
    },
    title: {
      type: String,
      default: ''
    }
  },
  render(h, context) {
    const { icon, title } = context.props
    const vnodes = []

    if (icon) {
      vnodes.push(h('div', {
        style: {
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          width: '100%'
        }
      }, [h('svg-icon', { props: { iconClass: icon } })]))
    }

    if (title) {
      if (title.length > 5) {
        vnodes.push(h('span', { slot: 'title', attrs: { title: title } }, title))
      } else {
        vnodes.push(h('span', { slot: 'title' }, title))
      }
    }
    return vnodes
  }
}
</script>

<style lang="scss" scoped>
/* 折叠状态下的样式 */
.el-menu--collapse {
  .svg-icon {
    display: flex !important;
    justify-content: center !important;
    align-items: center !important;
    margin: 0 !important;
  }
}
</style>
