export default function Notice({ children, error = false }) {
  if (!children) return null
  return <div className={error ? 'notice notice-error' : 'notice'} role={error ? 'alert' : 'status'}>{children}</div>
}
