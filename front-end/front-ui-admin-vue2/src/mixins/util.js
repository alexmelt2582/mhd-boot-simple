const utilMixin = {
  methods: {
    /**
     * 根据传入的列表和值转换为对应的 key
     * @param list
     * @param value
     * @returns {*|string|string}
     */
    convertValueToLabel(list, value) {
      let defaultValue = "";
      if (
        typeof value === "undefined" ||
        list === null ||
        typeof list !== "object"
      ) {
        console.warn("不合法的转换参数，请检查传入的值和列表是否正确");
        return defaultValue;
      }
      const item = list.find(item => item.value === value);
      return item ? item.label : defaultValue;
    }
  }
};

export default utilMixin;
