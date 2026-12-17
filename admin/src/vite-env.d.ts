/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Backend origin (no trailing /api/v1). Set on Vercel to the Render URL. */
  readonly VITE_API_URL?: string;
  readonly VITE_IAM_URL?: string;
  readonly VITE_IAM_REALM?: string;
  readonly VITE_IAM_CLIENT_ID?: string;
}
interface ImportMeta {
  readonly env: ImportMetaEnv;
}
