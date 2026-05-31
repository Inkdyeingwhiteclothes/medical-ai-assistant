export const routeLoadingEntries = {
  '/chat': {
    label: '\u533b\u7597\u95ee\u7b54',
    theme: 'fusion',
  },
  '/admin/tools': {
    label: 'AI \u5de5\u5177\u7ba1\u7406',
    theme: 'fusion',
  },
  '/admin/users': {
    label: '\u7cfb\u7edf\u7ea7\u7ba1\u7406',
    theme: 'fusion',
  },
  '/admin/document': {
    label: '\u77e5\u8bc6\u5e93\u6587\u6863',
    theme: 'fusion',
  },
  '/admin/prompt': {
    label: 'Prompt \u7ba1\u7406',
    theme: 'fusion',
  },
  '/usage': {
    label: '\u4f7f\u7528\u60c5\u51b5',
    theme: 'fusion',
  },
  '/health-solar-terms-3d': {
    label: '\u4e8c\u5341\u56db\u8282\u6c14 3D',
    theme: 'fusion',
  },
}

export const getRouteLoadingEntry = (path) => routeLoadingEntries[path] || null
