<template>
  <div id="app">
    <router-view />
    <theme-picker />
  </div>
</template>

<script>
import ThemePicker from "@/components/ThemePicker"
import F12DetectorMixin from '@/utils/F12DetectorMixin.js';

export default {
  name: "App",
  components: { ThemePicker },
  mixins: [F12DetectorMixin]
}
</script>
<style scoped>
#app .theme-picker {
  display: none;
}
</style>
