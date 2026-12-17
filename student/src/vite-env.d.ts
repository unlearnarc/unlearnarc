/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Backend origin (no trailing /api/v1). Set on Vercel to the Render URL. */
  readonly VITE_API_URL?: string;
  /** Combine IAM (Keycloak) origin. Leave empty to hide sign-in with Combine. */
  readonly VITE_IAM_URL?: string;
  readonly VITE_IAM_REALM?: string;
  readonly VITE_IAM_CLIENT_ID?: string;
}
interface ImportMeta {
  readonly env: ImportMetaEnv;
}

declare module '*.css' {
  const content: string;
  export default content;
}
