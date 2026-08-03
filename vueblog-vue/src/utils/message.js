import Element from 'element-ui'

const DURATION = 3 * 1000

export function showError(msg) {
  Element.Message.error(msg, {duration: DURATION})
}
