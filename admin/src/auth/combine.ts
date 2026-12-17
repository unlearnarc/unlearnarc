// import { IamBrowserClient } from '@combine/iam-browser';
//
// /**
//  * Administrators sign in with their Combine account. Only accounts holding the ADMIN role in the
//  * Combine IAM get in; the IAM token is traded once for a short admin session and is not kept.
// const url = (import.meta.env.VITE_IAM_URL ?? '').replace(/\/$/, '');
// const config = {
//   url,
//   realm: import.meta.env.VITE_IAM_REALM || 'combine',
//   clientId: import.meta.env.VITE_IAM_CLIENT_ID || 'unlearnarc-admin',
// };
//
// export const VIA_COMBINE_KEY = 'ua_admin_via_combine';
// export const COMBINE_CALLBACK_PATH = '/auth/combine';
// export const combineEnabled = Boolean(url);
//
// const newClient = () => new IamBrowserClient({ keycloak: { url: config.url, realm: config.realm, clientId: config.clientId } });
//
// async function reachable(): Promise<boolean> {
//   try {
//     const res = await fetch(`${config.url}/realms/${config.realm}/.well-known/openid-configuration`, { signal: AbortSignal.timeout(3000) });
//     return res.ok;
//   } catch {
//     return false;
//   }
// }
//
// export async function startCombineLogin(): Promise<void> {
//   if (!combineEnabled) throw new Error('Sign-in with Combine is not set up on this site.');
//   if (!(await reachable())) throw new Error('The Combine sign-in service is unreachable right now.');
//   const client = newClient();
//   await client.adapter.init({ pkceMethod: 'S256', checkLoginIframe: false });
//   await client.login({ redirectUri: `${window.location.origin}${COMBINE_CALLBACK_PATH}` });
// }
//
// export async function finishCombineLogin(): Promise<string> {
//   if (!combineEnabled) throw new Error('Sign-in with Combine is not set up on this site.');
//   const client = newClient();
//   const authenticated = await client.adapter.init({ pkceMethod: 'S256', checkLoginIframe: false });
//   const token = client.adapter.token;
//   if (!authenticated || !token) throw new Error('Sign-in with Combine was not completed.');
//   return token;
// }
//
// export async function combineLogout(): Promise<void> {
//   if (!combineEnabled || !(await reachable())) return;
//   const client = newClient();
//   await client.adapter.init({ pkceMethod: 'S256', checkLoginIframe: false });
//   await client.logout({ redirectUri: `${window.location.origin}/login` });
// }
export {};
